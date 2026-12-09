import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * 요구사항 추적표, JUnit 결과, 결함 관리대장, 커버리지 보고서를 읽어 완료 판정 결과를 Markdown으로 출력한다.
 * 실행: java tools/AcceptanceReport.java docs/requirements.csv build/test-results docs/defects.csv
 *       build/reports/jacoco/coverageReport/coverageReport.csv 2026-12-09
 * Maven 으로 실행했으면 build/test-results 대신 target, 커버리지 파일은 target/site/jacoco-merged/jacoco.csv 를 넘긴다.
 */
public class AcceptanceReport {

    record TestCase(String className, String name, boolean failed) {}

    record Requirement(String id, String text, List<String[]> tests) {}

    public static void main(String[] args) throws Exception {
        List<TestCase> cases = readJUnit(Path.of(args[1]));
        List<Requirement> reqs = readRequirements(Path.of(args[0]));
        List<String> problems = new ArrayList<>();

        System.out.println("# 테스트 결과 보고서");
        System.out.println();
        long totalFailed = cases.stream().filter(TestCase::failed).count();
        // 추적표에 연결되지 않은 테스트가 실패해도 미충족으로 판정한다.
        if (totalFailed > 0) {
            problems.add("테스트 실패 " + totalFailed + "건");
        }
        System.out.println("기준일: " + args[4] + ", 실행한 테스트: " + cases.size() + "건, 실패: " + totalFailed + "건");
        System.out.println();
        System.out.println("## 1. 요구사항별 결과");
        System.out.println();
        System.out.println("| ID | 요구사항 | 테스트 | 실패 | 결과 |");
        System.out.println("| --- | --- | --- | --- | --- |");
        for (Requirement r : reqs) {
            List<TestCase> matched = cases.stream().filter(c -> r.tests().stream().anyMatch(t ->
                    c.className().endsWith("." + t[0]) && Pattern.compile(t[1]).matcher(c.name()).find())).toList();
            long failed = matched.stream().filter(TestCase::failed).count();
            String result = matched.isEmpty() ? "미시험" : failed > 0 ? "실패" : "통과";
            if (!result.equals("통과")) {
                problems.add(r.id() + " " + result);
            }
            System.out.printf("| %s | %s | %d | %d | %s |%n", r.id(), r.text(), matched.size(), failed, result);
        }

        System.out.println();
        System.out.println("## 2. 종료되지 않은 결함");
        System.out.println();
        List<String[]> open = Files.readAllLines(Path.of(args[2])).stream()
                .filter(l -> !l.isBlank() && !l.startsWith("#"))
                .map(l -> Stream.of(l.split(",", -1)).map(String::strip).toArray(String[]::new))
                .filter(c -> !c[4].equals("종료"))
                .toList();
        System.out.println("| ID | 제목 | 등급 | 상태 |");
        System.out.println("| --- | --- | --- | --- |");
        for (String[] c : open) {
            System.out.printf("| %s | %s | %s | %s |%n", c[0], c[1], c[3], c[4]);
            if (c[3].equals("치명") || c[3].equals("높음")) {
                problems.add(c[0] + " " + c[3] + " " + c[4]);
            }
        }

        System.out.println();
        System.out.println("## 3. 커버리지");
        System.out.println();
        long[] line = new long[2];
        long[] branch = new long[2];
        Files.readAllLines(Path.of(args[3])).stream().skip(1).map(l -> l.split(",")).forEach(c -> {
            branch[0] += Long.parseLong(c[5]);
            branch[1] += Long.parseLong(c[6]);
            line[0] += Long.parseLong(c[7]);
            line[1] += Long.parseLong(c[8]);
        });
        double lineRatio = line[1] * 100.0 / (line[0] + line[1]);
        double branchRatio = branch[1] * 100.0 / (branch[0] + branch[1]);
        System.out.printf("라인 %.1f%%, 분기 %.1f%% (기준: 라인 90%% 이상)%n", lineRatio, branchRatio);
        if (lineRatio < 90.0) {
            problems.add("라인 커버리지 기준 미달");
        }

        System.out.println();
        System.out.println("## 4. 판정");
        System.out.println();
        if (problems.isEmpty()) {
            System.out.println("완료 기준을 모두 충족했습니다.");
        } else {
            System.out.println("완료 기준을 충족하지 못했습니다.");
            System.out.println();
            problems.forEach(p -> System.out.println("- " + p));
            System.exit(1);
        }
    }

    /** 요구사항 추적표를 읽는다. 테스트 열은 "클래스|정규식"을 ; 로 나눈 목록이다. */
    static List<Requirement> readRequirements(Path file) throws Exception {
        return Files.readAllLines(file).stream()
                .filter(l -> !l.isBlank() && !l.startsWith("#"))
                .map(l -> l.split(",", 3))
                .map(c -> new Requirement(c[0].strip(), c[1].strip(),
                        Stream.of(c[2].split(";")).map(String::strip).filter(t -> !t.isEmpty())
                                .map(t -> t.split("\\|", 2)).toList()))
                .toList();
    }

    /**
     * 폴더 아래의 JUnit 결과 파일(TEST-*.xml)을 모두 읽는다.
     * Gradle 은 build/test-results, Maven 은 target 을 넘긴다. Maven 의 target 에는 다른 XML 도 있어 이름으로 고른다.
     */
    static List<TestCase> readJUnit(Path dir) throws Exception {
        List<TestCase> result = new ArrayList<>();
        try (Stream<Path> files = Files.walk(dir)) {
            for (Path f : files.filter(p -> p.getFileName().toString().matches("TEST-.*\\.xml")).toList()) {
                NodeList list = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                        .parse(f.toFile()).getElementsByTagName("testcase");
                for (int i = 0; i < list.getLength(); i++) {
                    Element e = (Element) list.item(i);
                    boolean failed = e.getElementsByTagName("failure").getLength() > 0
                            || e.getElementsByTagName("error").getLength() > 0;
                    result.add(new TestCase(e.getAttribute("classname"), e.getAttribute("name"), failed));
                }
            }
        }
        return result;
    }
}
