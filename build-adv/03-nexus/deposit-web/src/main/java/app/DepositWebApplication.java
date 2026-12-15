package app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 표준프레임워크 업무 프로젝트의 시작 클래스.
 * 글에서는 빌드가 되는지만 확인하므로, Spring Boot 애플리케이션을 띄우는 코드만 둔다.
 */
@SpringBootApplication
public class DepositWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(DepositWebApplication.class, args);
    }
}
