package app;

import util.Util;

/** util 을 직접 쓰는 애플리케이션이다. 선택된 util 의 버전을 출력한다. */
public class App {

    public static void main(String[] args) {
        System.out.println("util " + Util.version());
    }
}
