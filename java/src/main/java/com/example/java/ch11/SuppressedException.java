package com.example.java.ch11;

/**
 * 11편 「억제된 예외」
 * try-with-resources 는 try 블록의 예외를 그대로 던지고, close 에서 난 예외는 억제된 예외로 붙인다.
 * 리소스는 연 순서의 반대로 닫힌다.
 */
public class SuppressedException {

    /** 열고 닫을 때 이름을 출력하고, use 와 close 가 모두 예외를 던지는 실습용 리소스. */
    static class Res implements AutoCloseable {
        private final String name;

        Res(String name) {
            this.name = name;
            System.out.println("open " + name);
        }

        void use() { throw new IllegalStateException("use " + name); }

        @Override
        public void close() {
            System.out.println("close " + name);
            throw new IllegalStateException("close " + name);
        }
    }

    public static void main(String[] args) {
        try (Res a = new Res("A"); Res b = new Res("B")) {
            b.use();
        } catch (IllegalStateException e) {
            System.out.println("caught " + e.getMessage());
            for (Throwable t : e.getSuppressed()) {
                System.out.println("suppressed " + t.getMessage());
            }
        }
    }
}
