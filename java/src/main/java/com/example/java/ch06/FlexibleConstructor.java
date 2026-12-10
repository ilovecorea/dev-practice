package com.example.java.ch06;

/**
 * 6편 「유연한 생성자 본문」
 * Java 25부터는 this(…) 앞에 검사 코드를 둘 수 있다.
 * Java 21까지 어떤 오류가 나는지는 versions/ch06/FlexibleConstructor 에서 확인한다.
 */
public class FlexibleConstructor {

    static class Temperature {
        final double celsius;

        Temperature(double celsius) {
            this.celsius = celsius;
        }

        Temperature(String text) {
            double v = Double.parseDouble(text.replace("C", ""));
            if (v < -273.15) throw new IllegalArgumentException("below absolute zero");
            this(v);
        }
    }

    public static void main(String[] args) {
        System.out.println(new Temperature("36.5C").celsius); // 36.5
        try {
            new Temperature("-300C");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage()); // below absolute zero
        }
    }
}
