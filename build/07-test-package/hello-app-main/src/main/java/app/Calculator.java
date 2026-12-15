package app;

/** 테스트 실습에 쓰는 계산 메서드를 모은 클래스. */
public class Calculator {
    /** 두 정수를 더한다. */
    public static int add(int a, int b) {
        return a + b;
    }

    /** a 를 b 로 나눈다. b 가 0 이면 ArithmeticException 이 발생한다. */
    public static int divide(int a, int b) {
        return a / b;
    }
}
