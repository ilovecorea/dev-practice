import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * 회귀 검증 도구.
 *   run     <입력.tsv> <기본 주소> <결과.tsv> [동시 요청 수]  입력의 거래를 보내고 응답을 저장한다(기본은 하나씩)
 *   compare <기준.tsv> <비교.tsv> [제외 목록 파일]            두 결과를 거래와 항목 단위로 대조한다
 * 입력 파일의 한 줄은 "테스트 ID<TAB>이름=값&이름=값" 이다. # 으로 시작하는 줄은 건너뛴다.
 * 결과 파일의 한 줄은 "테스트 ID<TAB>항목=값<TAB>항목=값..." 이고, 항목은 이름순이다.
 */
public class Regression {

    /** 원 단위 합계를 따로 보여 줄 금액 항목 */
    static final String[] AMOUNTS = {"bal", "aftBal", "intAmt", "tax", "netAmt"};

    public static void main(String[] args) throws Exception {
        if (args.length >= 4 && args[0].equals("run")) {
            run(Path.of(args[1]), args[2], Path.of(args[3]), args.length > 4 ? Integer.parseInt(args[4]) : 1);
        } else if (args.length >= 3 && args[0].equals("compare")) {
            compare(Path.of(args[1]), Path.of(args[2]), args.length > 3 ? Path.of(args[3]) : null);
        } else {
            System.err.println("사용: run <입력.tsv> <기본 주소> <결과.tsv> [동시 요청 수] | compare <기준.tsv> <비교.tsv> [제외 목록]");
            System.exit(2);
        }
    }

    // ---------- run ----------

    static void run(Path input, String base, Path output, int threads) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        List<String[]> cases = new ArrayList<>();
        for (String line : Files.readAllLines(input, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] f = line.split("\t", 2);
            cases.add(new String[] {f[0], f.length > 1 ? f[1] : ""});
        }
        // 기준값은 요청을 하나씩 보내 모은다. 레거시의 공유 SimpleDateFormat 은 동시 요청에서 틀린 값을 낸다(6편)
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<String>> results = new ArrayList<>();
        for (String[] c : cases) {
            results.add(pool.submit(() -> c[0] + call(client, base, c[1])));
        }
        try (BufferedWriter out = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            for (Future<String> r : results) {   // 입력 순서대로 적는다
                out.write(r.get());
                out.newLine();
            }
        }
        pool.shutdown();
        System.out.println(cases.size() + "건 저장: " + output);
    }

    /** 거래 하나를 보내고 "<TAB>항목=값..." 을 돌려준다 */
    static String call(HttpClient client, String base, String params) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/tx.do"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(encode(params))).build();
        HttpResponse<String> rsp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        Map<String, String> fields = new TreeMap<>();
        fields.put("_status", String.valueOf(rsp.statusCode()));
        if (rsp.body().trim().startsWith("{")) {
            fields.putAll(parseFlatJson(rsp.body()));
        } else {
            fields.put("_body", rsp.body().replaceAll("\\s+", " "));   // JSON 이 아닌 오류 화면
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : fields.entrySet()) {
            sb.append('\t').append(e.getKey()).append('=').append(e.getValue());
        }
        return sb.toString();
    }

    /** "acctNo=가나다&txCode=DP1001" 의 값을 UTF-8로 인코딩한다 */
    static String encode(String form) {
        List<String> parts = new ArrayList<>();
        for (String p : form.split("&")) {
            if (p.isEmpty()) continue;
            int i = p.indexOf('=');
            String k = i < 0 ? p : p.substring(0, i);
            String v = i < 0 ? "" : p.substring(i + 1);
            parts.add(URLEncoder.encode(k, StandardCharsets.UTF_8) + "=" + URLEncoder.encode(v, StandardCharsets.UTF_8));
        }
        return String.join("&", parts);
    }

    /** 중첩이 없는 JSON 객체를 이름과 값의 문자열로 읽는다 */
    static Map<String, String> parseFlatJson(String s) {
        Map<String, String> m = new TreeMap<>();
        int[] p = {s.indexOf('{') + 1};
        while (true) {
            skip(s, p);
            if (s.charAt(p[0]) == '}') break;
            String key = readString(s, p);
            skip(s, p);
            p[0]++;                       // :
            skip(s, p);
            String value;
            if (s.charAt(p[0]) == '"') {
                value = readString(s, p);
            } else {
                int start = p[0];
                while (",} \t\r\n".indexOf(s.charAt(p[0])) < 0) p[0]++;
                value = s.substring(start, p[0]);
            }
            m.put(key, value.replace("\t", " ").replace("\n", "\\n").replace("\r", ""));
            skip(s, p);
            if (s.charAt(p[0]) == ',') p[0]++;
        }
        return m;
    }

    static void skip(String s, int[] p) {
        while (Character.isWhitespace(s.charAt(p[0]))) p[0]++;
    }

    static String readString(String s, int[] p) {
        StringBuilder sb = new StringBuilder();
        p[0]++;                           // 여는 "
        while (true) {
            char c = s.charAt(p[0]++);
            if (c == '"') return sb.toString();
            if (c != '\\') { sb.append(c); continue; }
            char e = s.charAt(p[0]++);
            switch (e) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'u': sb.append((char) Integer.parseInt(s.substring(p[0], p[0] + 4), 16)); p[0] += 4; break;
                default: sb.append(e);    // \" \\ \/
            }
        }
    }

    // ---------- compare ----------

    static void compare(Path basePath, Path newPath, Path ignorePath) throws IOException {
        Map<String, Map<String, String>> base = load(basePath);
        Map<String, Map<String, String>> next = load(newPath);
        List<String[]> ignores = new ArrayList<>();   // {항목, 조건 항목, 조건 값}
        if (ignorePath != null) {
            for (String line : Files.readAllLines(ignorePath, StandardCharsets.UTF_8)) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] f = line.split("@", 2);       // 예: rspMsg@rspCd=E9999, *@_status=500
                String[] cond = f.length > 1 ? f[1].split("=", 2) : new String[] {null, null};
                ignores.add(new String[] {f[0], cond[0], cond[1]});
            }
        }

        int same = 0, diff = 0, ignored = 0;
        Map<String, Integer> diffByField = new TreeMap<>();
        Map<String, BigDecimal[]> sums = new LinkedHashMap<>();
        for (String a : AMOUNTS) sums.put(a, new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO});

        TreeSet<String> ids = new TreeSet<>(base.keySet());
        ids.addAll(next.keySet());
        for (String id : ids) {
            Map<String, String> b = base.get(id), n = next.get(id);
            if (b == null || n == null) {
                System.out.println("MISSING\t" + id + "\t" + (b == null ? "기준에 없음" : "비교에 없음"));
                diff++;
                continue;
            }
            for (String a : AMOUNTS) {
                sums.get(a)[0] = sums.get(a)[0].add(number(b.get(a)));
                sums.get(a)[1] = sums.get(a)[1].add(number(n.get(a)));
            }
            TreeSet<String> keys = new TreeSet<>(b.keySet());
            keys.addAll(n.keySet());
            boolean caseDiff = false;
            for (String k : keys) {
                String bv = b.get(k), nv = n.get(k);
                if (equal(bv, nv)) continue;
                if (isIgnored(k, b, ignores)) { ignored++; continue; }
                System.out.println("DIFF\t" + id + "\t" + k + "\t" + cut(bv) + "\t" + cut(nv));
                diffByField.merge(k, 1, Integer::sum);
                caseDiff = true;
            }
            if (caseDiff) diff++; else same++;
        }

        System.out.println("== 요약");
        System.out.println("거래\t" + ids.size() + "건\t같음 " + same + "\t다름 " + diff + "\t제외한 차이 " + ignored);
        for (Map.Entry<String, Integer> e : diffByField.entrySet()) {
            System.out.println("항목\t" + e.getKey() + "\t" + e.getValue() + "건");
        }
        System.out.println("== 금액 합계(원)");
        for (Map.Entry<String, BigDecimal[]> e : sums.entrySet()) {
            BigDecimal[] v = e.getValue();
            System.out.println(e.getKey() + "\t기준 " + v[0].toPlainString() + "\t비교 " + v[1].toPlainString()
                    + "\t차이 " + v[1].subtract(v[0]).toPlainString());
        }
    }

    static Map<String, Map<String, String>> load(Path path) throws IOException {
        Map<String, Map<String, String>> m = new LinkedHashMap<>();
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            String[] f = line.split("\t");
            Map<String, String> fields = new TreeMap<>();
            for (int i = 1; i < f.length; i++) {
                int eq = f[i].indexOf('=');
                fields.put(f[i].substring(0, eq), f[i].substring(eq + 1));
            }
            m.put(f[0], fields);
        }
        return m;
    }

    /** 숫자끼리는 값으로 비교한다(10 과 10.0 은 같다). 나머지는 글자로 비교한다 */
    static boolean equal(String a, String b) {
        if (a == null || b == null) return a == b;
        if (a.equals(b)) return true;
        try {
            return new BigDecimal(a).compareTo(new BigDecimal(b)) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static boolean isIgnored(String key, Map<String, String> base, List<String[]> ignores) {
        for (String[] r : ignores) {
            boolean match = r[0].equals(key) || (r[0].equals("*") && !key.equals("_status"));   // * 는 상태 코드를 뺀 모든 항목
            if (!match) continue;
            if (r[1] == null || r[2].equals(base.get(r[1]))) return true;
        }
        return false;
    }

    /** 긴 값(오류 화면 등)은 앞 60자만 보여 준다 */
    static String cut(String s) {
        return s != null && s.length() > 60 ? s.substring(0, 60) + "..." : s;
    }

    static BigDecimal number(String s) {
        if (s == null) return BigDecimal.ZERO;
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
