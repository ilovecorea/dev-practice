package com.example.java.ch08;

/**
 * 8편 「타입 매개변수 선언」
 * Box<String> 의 get() 은 String 을, Pair<String, Integer> 의 value 는 Integer 를 돌려준다.
 * 그래서 형 변환 없이 값을 꺼낼 수 있다.
 */
public class BoxPair {

    static class Box<T> {
        private final T value;

        Box(T value) {
            this.value = value;
        }

        T get() {
            return value;
        }
    }

    static class Pair<K, V> {
        final K key;
        final V value;

        Pair(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    public static void main(String[] args) {
        Box<String> b = new Box<>("Kim");
        String s = b.get();
        Pair<String, Integer> p = new Pair<>("age", 30);
        int age = p.value;   // Integer 가 int 로 언박싱된다
        System.out.println(s + " " + p.key + " " + age);
    }
}
