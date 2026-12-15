import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * iBATIS 2 SQL 맵을 MyBatis 3 매퍼 XML로 바꾼다.
 *
 * 사용: java tools/SqlMapConvert.java <SQL 맵 폴더> <매퍼 폴더> [--write]
 * --write 가 없으면 바꿀 내용만 출력하고 파일은 만들지 않는다.
 * sql-map-config.xml 처럼 sqlMap 이 아닌 파일은 건너뛴다.
 *
 * 규칙 1. DOCTYPE 과 루트 태그(sqlMap)를 MyBatis 매퍼의 것으로 바꾼다.
 * 규칙 2. parameterClass 는 parameterType, resultClass 는 resultType 으로 바꾼다.
 * 규칙 3. #name# 은 #{name}, #name:TYPE# 은 #{name,jdbcType=TYPE}, $name$ 은 ${name} 으로 바꾼다.
 * 규칙 4. 동적 SQL 태그 가운데 prepend 가 없는 isNotEmpty, isEmpty, isNotNull, isNull 은 <if> 로 바꾼다.
 * 그 밖의 동적 SQL 태그(dynamic, iterate, prepend 가 있는 태그 등)는 바꾸지 않고 수작업 대상으로 출력한다.
 * ${} 치환은 바꾸되, 입력값 검증을 확인하도록 수작업 대상으로 함께 출력한다.
 */
public class SqlMapConvert {

    static final Pattern DOCTYPE = Pattern.compile("<!DOCTYPE sqlMap[^>]*>");
    static final Pattern PARAM = Pattern.compile("#(\\w+)(?::(\\w+))?#");
    static final Pattern RAW = Pattern.compile("\\$(\\w+)\\$");
    static final Pattern COND = Pattern.compile("<(isNotEmpty|isEmpty|isNotNull|isNull) property=\"(\\w+)\">");
    static final Pattern COND_END = Pattern.compile("</(isNotEmpty|isEmpty|isNotNull|isNull)>");
    static final Pattern OTHER = Pattern.compile("<(dynamic|iterate|is\\w+)\\b[^>]*>");
    static final Pattern STATEMENT = Pattern.compile("<(select|insert|update|delete|statement|procedure)\\s+id=\"(\\w+)\"");

    static final Map<String, String> TEST = Map.of(
            "isNotEmpty", "%s != null and %s != ''",
            "isEmpty", "%s == null or %s == ''",
            "isNotNull", "%s != null",
            "isNull", "%s == null");

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("사용: java SqlMapConvert.java <SQL 맵 폴더> <매퍼 폴더> [--write]");
            System.exit(2);
        }
        Path from = Path.of(args[0]);
        Path to = Path.of(args[1]);
        boolean write = args.length > 2 && args[2].equals("--write");

        List<Path> files;
        try (Stream<Path> s = Files.walk(from)) {
            files = s.filter(p -> p.toString().endsWith(".xml")).sorted().toList();
        }

        Map<String, Integer> count = new TreeMap<>();
        List<String> manual = new ArrayList<>();

        for (Path file : files) {
            String src = Files.readString(file, StandardCharsets.UTF_8);
            String name = from.relativize(file).toString();
            if (!src.contains("<sqlMap namespace=")) {
                System.out.println("건너뜀 " + name + ": sqlMap 파일이 아님");
                continue;
            }
            String out = src;

            // 규칙 1
            out = DOCTYPE.matcher(out).replaceAll(Matcher.quoteReplacement(
                    "<!DOCTYPE mapper PUBLIC \"-//mybatis.org//DTD Mapper 3.0//EN\"\n"
                    + "        \"https://mybatis.org/dtd/mybatis-3-mapper.dtd\">"));
            out = out.replace("<sqlMap ", "<mapper ").replace("</sqlMap>", "</mapper>");

            // 규칙 2
            out = out.replace("parameterClass=", "parameterType=").replace("resultClass=", "resultType=");

            // 규칙 3
            int params = 0;
            Matcher m = PARAM.matcher(out);
            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                String repl = m.group(2) == null ? "#{" + m.group(1) + "}"
                        : "#{" + m.group(1) + ",jdbcType=" + m.group(2) + "}";
                m.appendReplacement(sb, Matcher.quoteReplacement(repl));
                params++;
            }
            m.appendTail(sb);
            out = sb.toString();
            m = RAW.matcher(out);
            sb = new StringBuilder();
            int raws = 0;
            while (m.find()) {
                m.appendReplacement(sb, Matcher.quoteReplacement("${" + m.group(1) + "}"));
                raws++;
            }
            m.appendTail(sb);
            out = sb.toString();

            // 규칙 4
            int conds = 0;
            m = COND.matcher(out);
            sb = new StringBuilder();
            while (m.find()) {
                String p = m.group(2);
                String test = String.format(TEST.get(m.group(1)), p, p);
                m.appendReplacement(sb, Matcher.quoteReplacement("<if test=\"" + test + "\">"));
                conds++;
            }
            m.appendTail(sb);
            out = COND_END.matcher(sb.toString()).replaceAll("</if>");

            // 남은 iBATIS 동적 태그는 수작업 대상
            m = OTHER.matcher(out);
            while (m.find()) {
                manual.add(name + ": " + m.group());
            }

            // 문장 수가 그대로인지 확인
            int before = (int) STATEMENT.matcher(src).results().count();
            int after = (int) STATEMENT.matcher(out).results().count();
            if (before != after) {
                manual.add(name + ": SQL 문장 수가 달라짐(" + before + " -> " + after + ")");
            }
            if (out.contains("#") && out.replaceAll("#\\{[^}]*\\}", "").contains("#")) {
                manual.add(name + ": 바꾸지 못한 # 이 남아 있음");
            }

            if (raws > 0) {
                manual.add(name + ": ${} 치환 " + raws + "개(값을 SQL 문장에 그대로 넣으므로 입력값 검증 확인)");
            }

            count.merge("SQL 문장", after, Integer::sum);
            count.merge("파라미터 #{}", params, Integer::sum);
            count.merge("치환 ${}", raws, Integer::sum);
            count.merge("동적 SQL <if>", conds, Integer::sum);

            Path target = to.resolve(name);
            System.out.println((write ? "변환 " : "변환 예정 ") + name + " -> " + target
                    + ": 문장 " + after + "개, #{} " + params + "개, <if> " + conds + "개");
            if (write) {
                Files.createDirectories(target.getParent());
                Files.writeString(target, out, StandardCharsets.UTF_8);
            }
        }
        count.forEach((k, v) -> System.out.println("합계 " + k + ": " + v));
        manual.forEach(s -> System.out.println("수작업 " + s));
    }
}
