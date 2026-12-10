package com.example.java.ch08;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 8편 「상한 와일드카드와 하한 와일드카드」
 * 값을 꺼내기만 하는 매개변수는 ? extends, 값을 넣기만 하는 매개변수는 ? super 로 선언한다.
 */
public class Wildcards {

    static double sum(List<? extends Number> numbers) {
        double total = 0;
        for (Number n : numbers) {
            total += n.doubleValue();
        }
        return total;
    }

    static void addNumbers(List<? super Integer> target) {
        for (int i = 1; i <= 3; i++) {
            target.add(i);
        }
    }

    public static void main(String[] args) {
        System.out.println(sum(Arrays.asList(1, 2, 3)));   // 6.0 (List<Integer>)
        System.out.println(sum(Arrays.asList(1.5, 2.5)));  // 4.0 (List<Double>)

        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        addNumbers(numbers);
        addNumbers(objects);
        System.out.println(numbers + " " + objects);       // [1, 2, 3] [1, 2, 3]
    }
}
