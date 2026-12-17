import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

// Java 8에 추가된 반복 어노테이션: 같은 어노테이션을 한 곳에 여러 번 붙인다.
public class RepeatableDemo {

    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(Roles.class)
    @interface Role {
        String value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Roles {
        Role[] value();
    }

    @Role("TELLER")
    @Role("MANAGER")
    static class CancelTransaction {}

    public static void main(String[] args) {
        for (Role role : CancelTransaction.class.getAnnotationsByType(Role.class)) {
            System.out.println(role.value());
        }
        System.out.println(CancelTransaction.class.getAnnotation(Role.class));
        System.out.println(
                CancelTransaction.class.getAnnotation(Roles.class).value().length);
    }
}
