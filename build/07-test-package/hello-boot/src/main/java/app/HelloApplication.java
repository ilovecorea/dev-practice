package app;

import greet.Greeter;
import java.util.ServiceLoader;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 7편 "Spring Boot 실행 JAR 파일" 절의 앱.
 *
 * <p>시작한 뒤 {@link CommandLineRunner} 로 인사말을 출력하고 끝난다. 웹 의존성이 없으므로 서버를 띄우지 않는다.
 * 실행 JAR 파일에는 greet-ko, greet-en JAR 파일이 풀리지 않은 채 BOOT-INF/lib 에 들어가므로,
 * 서비스 파일을 합치는 설정 없이도 두 구현체를 모두 찾는다.
 */
@SpringBootApplication
public class HelloApplication implements CommandLineRunner {
    public static void main(String[] args) {
        SpringApplication.run(HelloApplication.class, args);
    }

    /** 스프링 컨테이너가 준비된 뒤 한 번 실행된다. 클래스패스의 Greeter 구현체마다 인사말을 출력한다. */
    @Override
    public void run(String... args) {
        for (Greeter greeter : ServiceLoader.load(Greeter.class)) {
            System.out.println(greeter.greet("부트"));
        }
    }
}
