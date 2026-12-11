// 중급 3편: toMap 의 중복 키 메시지. Java 8은 키가 아니라 먼저 들어간 값을 알려 준다.
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ToMapDup {
    /** 이름, 팀, 나이를 저장하는 회원. */
    static class Member {
        private final String name;
        private final String team;
        private final int age;

        Member(String name, String team, int age) {
            this.name = name;
            this.team = team;
            this.age = age;
        }

        String getName() { return name; }
        String getTeam() { return team; }
        int getAge() { return age; }
    }

    /** "결과 모으기" 절의 예제가 함께 쓰는 회원 다섯 명. */
    static final List<Member> members = Arrays.asList(
        new Member("Kim", "dev", 31), new Member("Lee", "ops", 27),
        new Member("Park", "dev", 24), new Member("Choi", "ops", 35), new Member("Seo", "qa", 29));

    public static void main(String[] args) {
        try {
            members.stream().collect(Collectors.toMap(Member::getTeam, Member::getName));
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
