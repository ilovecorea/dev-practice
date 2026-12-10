package com.example.java.ch11;

/**
 * 11편 「finally 사용 시 예외 유실」
 * finally 에서 리소스를 닫다가 예외가 나면, try 블록에서 먼저 난 예외("use")는 버려지고 close 의 예외만 남는다.
 * 글의 코드는 예외로 프로그램이 끝나지만, 여기서는 바깥에서 예외를 잡아 메시지를 출력한다.
 */
public class FinallyLosesException {

    static class Res implements AutoCloseable {
        void use() { throw new IllegalStateException("use"); }
        @Override public void close() { throw new IllegalStateException("close"); }
    }

    public static void main(String[] args) {
        try {
            Res r = new Res();
            try {
                r.use();
            } finally {
                r.close();
            }
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());                // close ("use" 가 아니다)
            System.out.println(e.getSuppressed().length);      // 0 (먼저 난 예외는 어디에도 남지 않는다)
        }
    }
}
