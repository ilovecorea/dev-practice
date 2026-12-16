import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// 고정 길이 전문의 항목 길이(바이트)를 필드에 적는 어노테이션
@Retention(RetentionPolicy.RUNTIME)   // 실행 중에 리플렉션으로 읽으려면 RUNTIME 이어야 한다
@Target(ElementType.FIELD)
public @interface FixedLength {
    int value();
    int order();
}
