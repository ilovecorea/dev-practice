// 클래스마다 어느 클래스 로더가 읽었는지,
// 그 클래스 로더의 부모가 무엇인지 출력한다.
public class LoaderChain {

    public static void main(String[] args) throws Exception {
        show(String.class);
        show(Class.forName("sun.net.spi.nameservice.dns.DNSNameService"));
        show(LoaderChain.class);

        System.out.println("-- 앱 클래스 로더의 부모");
        ClassLoader loader = LoaderChain.class.getClassLoader();
        while (loader != null) {
            System.out.println(loader);
            loader = loader.getParent();
        }
        System.out.println("null (부트스트랩 클래스 로더)");
    }

    static void show(Class<?> c) {
        // 부트스트랩 클래스 로더가 읽은 클래스는 getClassLoader() 가 null 이다.
        System.out.println(c.getName() + " -> " + c.getClassLoader());
    }
}
