// try-with-resources 는 close 에서 발생한 예외를 원래 예외에 붙여 둔다.
public class SuppressedDemo {

    static class Conn implements AutoCloseable {
        @Override
        public void close() throws Exception {
            throw new IllegalStateException("close 실패");
        }
    }

    static void finallyClose() throws Exception {
        Conn c = new Conn();
        try {
            throw new IllegalArgumentException("조회 실패");
        } finally {
            // 여기서 던진 예외가 조회 실패 예외를 덮는다
            c.close();
        }
    }

    static void tryWithResources() throws Exception {
        try (Conn c = new Conn()) {
            throw new IllegalArgumentException("조회 실패");
        }
    }

    public static void main(String[] args) {
        try {
            finallyClose();
        } catch (Exception e) {
            System.out.println("finally: " + e + ", suppressed "
                    + e.getSuppressed().length + "개");
        }
        try {
            tryWithResources();
        } catch (Exception e) {
            System.out.println("try-with-resources: " + e + ", suppressed = "
                    + e.getSuppressed()[0]);
        }
    }
}
