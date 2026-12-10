// 10편 「break 누락과 fall-through」
// break 가 빠진 switch 는 오류 없이 컴파일된다. -Xlint:fallthrough 를 붙이면 경고로 알려 준다.
public class FallThroughLint {
    static String kind(String day) {
        String r;
        switch (day) {
            case "MON":
                r = "start";
            default:
                r = "weekday";
        }
        return r;
    }
}
