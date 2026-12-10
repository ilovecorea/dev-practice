package com.example.java.ch05;

import java.nio.file.Path;
import java.util.ArrayList;

/**
 * 5편 「var 사용 기준」
 * var 는 오른쪽 초기값만 보고도 타입을 알 수 있을 때 쓴다.
 * 글의 코드에 나오는 User, service, request 는 컴파일되도록 이 파일 안에 간단히 만들었다.
 */
public class VarStyle {

    record User(String name) {}

    static class Request {}

    static class Service {
        String process(Request request) {
            return "done";
        }
    }

    public static void main(String[] args) {
        var users = new ArrayList<User>();       // 오른쪽에 타입이 보임
        var path = Path.of("/var/log/app.log");  // 메서드 이름으로 타입을 알 수 있음

        var service = new Service();
        var request = new Request();
        var result = service.process(request);   // 반환 타입을 알려면 메서드를 찾아봐야 함
        var count = 0;                           // long이 필요한 계산인지 알 수 없음

        System.out.println(users.size() + " " + path.getFileName() + " " + result + " " + count);
    }
}
