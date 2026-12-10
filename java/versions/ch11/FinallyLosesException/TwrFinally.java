public class TwrFinally {
    static class Res implements AutoCloseable {
        void use() { throw new IllegalStateException("use"); }
        @Override public void close() { throw new IllegalStateException("close"); }
    }

    public static void main(String[] args) {
        Res r = new Res();
        try {
            r.use();
        } finally {
            r.close();
        }
    }
}
