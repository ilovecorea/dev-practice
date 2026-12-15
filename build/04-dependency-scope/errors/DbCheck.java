package demo;

public class DbCheck {
    public static String driverName() {
        return org.h2.Driver.class.getName();
    }
}

// "runtime 범위와 컴파일 오류" 절의 예제다. 일부러 컴파일되지 않는다.
// m-app/src/main/java/demo/ 에 복사해 ./mvnw compile 을 실행하면, H2가 runtime 범위라
// 소스 컴파일 클래스패스에 없으므로 "package org.h2 does not exist" 오류가 난다.
// 글의 오류 메시지와 줄 번호([5,22])가 같게 나오도록 설명 주석을 클래스 뒤에 두었다.
