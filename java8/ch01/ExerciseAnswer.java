import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// 연습 문제 2의 풀이: 버전 문자열을 문자열 순서와 업데이트 번호 순서로 정렬한다.
public class ExerciseAnswer {

    // UpdateNumber.updateOf 와 같은 방법으로 업데이트 번호를 꺼낸다.
    static int updateOf(String version) {
        int underscore = version.indexOf('_');
        if (underscore < 0) {
            return 0;
        }
        return Integer.parseInt(version.substring(underscore + 1).split("-")[0]);
    }

    public static void main(String[] args) {
        List<String> versions = Arrays.asList(
                "1.8.0_92", "1.8.0_514", "1.8.0_202", "1.8.0_191");

        List<String> byText = new ArrayList<>(versions);
        Collections.sort(byText);
        System.out.println("문자열 순서: " + byText);

        List<String> byUpdate = new ArrayList<>(versions);
        byUpdate.sort(Comparator.comparingInt(ExerciseAnswer::updateOf));
        System.out.println("업데이트 번호 순서: " + byUpdate);

        // 8u211 이상이면 Oracle JDK 의 운영 사용이 유료다.
        for (String v : byUpdate) {
            System.out.println(v + " -> 8u211 이상: " + (updateOf(v) >= 211));
        }
    }
}
