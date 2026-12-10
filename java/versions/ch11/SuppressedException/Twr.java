public class Twr {
    static class Res implements AutoCloseable {
        private final String name;
        Res(String name) { this.name = name; System.out.println("open " + name); }
        void use() { throw new IllegalStateException("use " + name); }
        @Override public void close() {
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
