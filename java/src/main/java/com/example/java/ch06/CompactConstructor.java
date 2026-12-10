package com.example.java.ch06;

/**
 * 6편 「컴팩트 생성자로 값 검사하기」
 * 컴팩트 생성자에는 매개변수 목록 없이 검사 코드만 적는다. 필드에 값을 대입하는 코드는 컴파일러가 추가한다.
 */
public class CompactConstructor {

    record Range(int start, int end) {
        Range {
            if (start > end) {
                throw new IllegalArgumentException("start > end: " + start + " > " + end);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println(new Range(1, 3)); // Range[start=1, end=3]
        try {
            new Range(5, 1);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage()); // start > end: 5 > 1
        }
    }
}
