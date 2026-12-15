package app;

import greet.Greeter;
import java.util.ServiceLoader;

public class Main { // 앱의 시작 클래스. java -jar 로 실행하려면 매니페스트의 Main-Class 에 이 클래스를 적는다.
    public static void main(String[] args) {
        for (Greeter greeter : ServiceLoader.load(Greeter.class)) {
            System.out.println(greeter.greet("빌드"));
        }
        System.out.println("1 + 2 = " + Calculator.add(1, 2));
    }
}

// ServiceLoader.load 는 클래스패스에 있는 META-INF/services/greet.Greeter 파일을 모두 읽어 구현체를 만든다.
// greet-ko 와 greet-en 이 모두 클래스패스에 있으면 인사말이 두 줄 출력되고, 서비스 파일 하나가 사라진
// 의존성 포함 JAR 파일에서는 한 줄만 출력된다. 오류는 발생하지 않는다.
// 주석을 클래스 뒤에 둔 것은 글의 오류 출력(Main.java:8)과 줄 번호를 맞추기 위해서다.
