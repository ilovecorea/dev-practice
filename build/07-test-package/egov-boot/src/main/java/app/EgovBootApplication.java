package app;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 표준프레임워크 Boot Parent 로 만든 실행 JAR 파일이 java -jar 로 실행되는지 확인하는 앱.
 * 시작한 뒤 Spring Boot 버전을 출력하고 끝난다.
 */
@SpringBootApplication
public class EgovBootApplication implements CommandLineRunner {
    public static void main(String[] args) {
        SpringApplication.run(EgovBootApplication.class, args);
    }

    @Override
    public void run(String... args) {
        // Boot Parent 5.1.0 이 상속하는 Spring Boot 버전(3.5.16)이 출력된다
        System.out.println("Spring Boot " + SpringBootVersion.getVersion());
    }
}
