import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 업무 서비스 소스를 새 공통 모듈에 맞게 바꾼다.
 *
 * 사용: java tools/TxServiceConvert.java <소스 폴더> <tx-mapping.properties> [--write]
 * --write 가 없으면 바꿀 내용만 출력하고 파일은 바꾸지 않는다.
 *
 * 규칙 1. tx-mapping.properties 의 "거래 코드=빈 이름" 을 읽어,
 *         @Service("빈 이름") 위에 @TxCode("거래 코드") 를 추가한다.
 *         거래 코드가 두 번 나오거나 빈 하나가 거래 코드 여러 개를 처리하면 수작업 대상으로 출력한다.
 * 규칙 2. @Resource(name = "x") 로 주입받는 필드 x 를 final 필드와 생성자 주입으로 바꾼다.
 *         빈 이름과 필드 이름이 다르거나 생성자가 이미 있으면 바꾸지 않고 수작업 대상으로 출력한다.
 */
public class TxServiceConvert {

    static final Pattern SERVICE = Pattern.compile("(?m)^([ \\t]*)@Service\\(\"(\\w+)\"\\)");
    static final Pattern RESOURCE = Pattern.compile(
            "(?m)^([ \\t]+)@Resource\\(name = \"(\\w+)\"\\)\\R[ \\t]+private (\\w+) (\\w+);");
    static final Pattern CLASS = Pattern.compile("public class (\\w+)");
    static final Pattern IMPORT = Pattern.compile("(?m)^import [\\w.]+;\\R");

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("사용: java TxServiceConvert.java <소스 폴더> <tx-mapping.properties> [--write]");
            System.exit(2);
        }
        Path root = Path.of(args[0]);
        boolean write = args.length > 2 && args[2].equals("--write");

        // 매핑 파일을 줄 단위로 읽는다. Properties 로 읽으면 중복된 거래 코드를 뒤의 값으로 덮어써 알 수 없다.
        List<String> manual = new ArrayList<>();
        Map<String, String> beanOfCode = new HashMap<>();
        Map<String, List<String>> codesOfBean = new TreeMap<>();
        for (String line : Files.readAllLines(Path.of(args[1]), StandardCharsets.UTF_8)) {
            line = line.strip();
            if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                continue;
            }
            String code = line.substring(0, line.indexOf('=')).strip();
            String bean = line.substring(line.indexOf('=') + 1).strip();
            String old = beanOfCode.put(code, bean);
            if (old != null) {
                manual.add("매핑 파일의 거래 코드 " + code + " 가 두 번 나옴(" + old + ", " + bean + ")");
            }
            codesOfBean.computeIfAbsent(bean, k -> new ArrayList<>()).add(code);
        }
        Map<String, String> codeOfBean = new HashMap<>();
        codesOfBean.forEach((bean, codes) -> {
            if (codes.size() == 1) {
                codeOfBean.put(bean, codes.get(0));
            } else {
                manual.add("매핑 파일의 빈 " + bean + " 이 거래 코드 여러 개를 처리함" + codes);
            }
        });

        List<Path> files;
        try (Stream<Path> s = Files.walk(root)) {
            files = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }

        Set<String> foundBeans = new HashSet<>();
        Map<String, Integer> count = new TreeMap<>();

        for (Path file : files) {
            String src = Files.readString(file, StandardCharsets.UTF_8);
            String out = src;
            List<String> done = new ArrayList<>();
            String name = root.relativize(file).toString();

            // 규칙 1: @TxCode 추가
            Matcher m = SERVICE.matcher(out);
            if (m.find()) {
                String bean = m.group(2);
                String code = codeOfBean.get(bean);
                if (code != null) {
                    foundBeans.add(bean);
                    if (!out.contains("@TxCode(")) {
                        out = out.substring(0, m.start()) + m.group(1) + "@TxCode(\"" + code + "\")\n"
                                + out.substring(m.start());
                        out = addImport(out, "com.example.fw.TxCode");
                        done.add("@TxCode(\"" + code + "\")");
                        count.merge("@TxCode 추가", 1, Integer::sum);
                    }
                }
            }

            // 규칙 2: @Resource 필드를 생성자 주입으로
            List<String[]> fields = new ArrayList<>();
            StringBuilder sb = new StringBuilder();
            Matcher cls = CLASS.matcher(out);
            boolean hasCtor = cls.find() && out.contains("public " + cls.group(1) + "(");
            m = RESOURCE.matcher(out);
            int last = 0;
            int endOfFields = -1;
            while (m.find()) {
                String indent = m.group(1), bean = m.group(2), type = m.group(3), field = m.group(4);
                sb.append(out, last, m.start());
                if (hasCtor) {
                    sb.append(m.group());
                    manual.add(name + ": 생성자가 이미 있음(필드 " + field + ")");
                } else if (bean.equals(field)) {
                    sb.append(indent).append("private final ").append(type).append(' ').append(field).append(';');
                    fields.add(new String[] {type, field});
                    count.merge("생성자 주입으로 바꾼 필드", 1, Integer::sum);
                } else {
                    sb.append(m.group());
                    manual.add(name + ": 빈 이름(" + bean + ")과 필드 이름(" + field + ")이 다름");
                }
                last = m.end();
                endOfFields = sb.length();
            }
            sb.append(out.substring(last));
            if (!fields.isEmpty()) {
                Matcher c = CLASS.matcher(out);
                if (!c.find()) {
                    manual.add(name + ": 클래스 이름을 찾지 못함");
                } else {
                    StringBuilder ctor = new StringBuilder("\n\n    public " + c.group(1) + "(");
                    for (int i = 0; i < fields.size(); i++) {
                        ctor.append(i == 0 ? "" : ", ").append(fields.get(i)[0]).append(' ').append(fields.get(i)[1]);
                    }
                    ctor.append(") {\n");
                    for (String[] f : fields) {
                        ctor.append("        this.").append(f[1]).append(" = ").append(f[1]).append(";\n");
                    }
                    ctor.append("    }");
                    sb.insert(endOfFields, ctor);
                    out = sb.toString();
                    done.add("생성자 주입 " + fields.size() + "개");
                }
            }
            if (!out.contains("@Resource")) {
                out = out.replace("import jakarta.annotation.Resource;\n\n", "")
                         .replace("import jakarta.annotation.Resource;\n", "");
            }

            if (out.contains("implements TxService") && !out.contains("@TxCode(")) {
                manual.add(name + ": TxService 구현체에 @TxCode 를 붙이지 못함(@Service(\"빈 이름\") 꼴이 아니거나 매핑 파일에 빈 이름이 없음)");
            }
            if (out.contains("@Resource")) {
                manual.add(name + ": @Resource 가 남아 있음");
            }
            if (!done.isEmpty()) {
                System.out.println((write ? "변경 " : "변경 예정 ") + name + ": " + String.join(", ", done));
                if (write) {
                    Files.writeString(file, out, StandardCharsets.UTF_8);
                }
            }
        }

        for (String bean : codeOfBean.keySet()) {
            if (!foundBeans.contains(bean)) {
                manual.add("매핑 파일의 " + codeOfBean.get(bean) + "=" + bean + ": @Service(\"" + bean + "\") 를 찾지 못함");
            }
        }
        count.forEach((k, v) -> System.out.println("합계 " + k + ": " + v));
        manual.forEach(s -> System.out.println("수작업 " + s));
    }

    /** import 를 마지막 import 문 뒤에 추가한다. 이미 있으면 그대로 둔다. */
    static String addImport(String src, String type) {
        String line = "import " + type + ";";
        if (src.contains(line)) {
            return src;
        }
        Matcher m = IMPORT.matcher(src);
        int end = -1;
        while (m.find()) {
            end = m.end();
        }
        return end < 0 ? src : src.substring(0, end) + line + "\n" + src.substring(end);
    }
}
