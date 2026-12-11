// 중급 8편 "모듈 import 선언" 절 (Java 25, JEP 511).
// import module java.base 한 줄로 java.base 모듈이 공개한 패키지(java.util, java.util.stream 등)를 모두 가져온다.
// 실행: java Words.java
import module java.base;

public class Words {
    public static void main(String[] args) {
        List<String> words = List.of("java", "module", "jlink");
        Map<Integer, List<String>> byLength = words.stream()
                .collect(Collectors.groupingBy(String::length));
        System.out.println(byLength);
    }
}
