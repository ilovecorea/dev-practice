package greet.en;

import greet.Greeter;

/** 영어 구현체. 이름 앞에 "Hello, "를 붙인다. */
public class EnGreeter implements Greeter {
    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }
}
