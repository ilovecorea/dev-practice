// java.version 에서 업데이트 번호를 꺼내 기준 번호와 비교한다.
public class UpdateNumber {

    // "1.8.0_514" 는 514, "1.8.0" 은 0, Java 8이 아니면 -1을 돌려준다.
    static int updateOf(String version) {
        if (!version.startsWith("1.8.0")) {
            return -1;
        }
        int underscore = version.indexOf('_');
        if (underscore < 0) {
            return 0;
        }
        // "1.8.0_514-ea" 처럼 뒤에 붙은 식별자는 버린다.
        String digits = version.substring(underscore + 1).split("-")[0];
        return Integer.parseInt(digits);
    }

    public static void main(String[] args) {
        String version = System.getProperty("java.version");
        int update = updateOf(version);
        System.out.println("java.version = " + version);
        if (update < 0) {
            System.out.println("Java 8이 아닙니다.");
            return;
        }
        System.out.println("업데이트 번호 = " + update);
        System.out.println("8u191 이상(컨테이너 메모리 인식) = " + (update >= 191));
        System.out.println("8u262 이상(JFR) = " + (update >= 262));
        System.out.println("8u372 이상(cgroup v2 인식) = " + (update >= 372));
    }
}
