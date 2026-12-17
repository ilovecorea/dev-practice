import lombok.Value;

// Lombok 의 @Value 는 컴파일할 때
// equals, hashCode, toString, 생성자, getter 를 만들고,
// 클래스를 final 로, 필드를 private final 로 바꾼다.
@Value
public class LombokRate {
    String code;
    double rate;
}
