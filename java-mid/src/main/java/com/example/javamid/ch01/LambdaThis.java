package com.example.javamid.ch01;

/**
 * 중급 1편 "람다식의 this" 절. 글의 This 클래스다.
 * 익명 클래스에서 this 는 익명 클래스 자신의 객체이고, 람다식에서 this 는 람다식을 감싼 클래스의 객체다.
 *
 * 글은 패키지 없이 This 라는 이름으로 실행해 "anonymous: This$1" 을 출력한다.
 * 이 프로젝트에서는 패키지와 클래스 이름이 달라 익명 클래스 이름이 길게 나온다.
 * 글과 같은 출력은 versions/ch01/This 에서 확인한다.
 */
public class LambdaThis {
    private final String name = "outer";

    @Override
    public String toString() {
        return "This(" + name + ")";
    }

    void run() {
        Runnable anon = new Runnable() {
            @Override
            public void run() {
                // 여기서 this 는 컴파일러가 만든 익명 클래스(LambdaThis$1)의 객체다.
                System.out.println("anonymous: " + this.getClass().getName());
            }
        };
        // 여기서 this 는 바깥 LambdaThis 객체다. 그래서 위의 toString 이 호출된다.
        Runnable lambda = () -> System.out.println("lambda: " + this);
        anon.run();
        lambda.run();
    }

    public static void main(String[] args) {
        new LambdaThis().run();
    }
}
