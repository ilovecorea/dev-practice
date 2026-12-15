package greet.ko;

import greet.Greeter;

/** 한국어 구현체. 이름 앞에 "안녕하세요, "를 붙인다. */
public class KoGreeter implements Greeter {
    @Override
    public String greet(String name) {
        return "안녕하세요, " + name;
    }
}
