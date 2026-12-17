import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

// 같은 Counter 를 클래스 로더 두 개로 읽는다(WAS에 배포한 웹 앱 두 개와 같다).
public class TwoLoaders {

    public static void main(String[] args) throws Exception {
        URL[] path = { new File(args[0]).toURI().toURL() };
        // 부모를 확장 클래스 로더로 두어 앱 클래스 로더가 Counter 를 못 찾게 한다.
        ClassLoader ext = ClassLoader.getSystemClassLoader().getParent();
        URLClassLoader loaderA = new URLClassLoader(path, ext);
        URLClassLoader loaderB = new URLClassLoader(path, ext);

        Class<?> a = loaderA.loadClass("Counter");
        Class<?> b = loaderB.loadClass("Counter");
        System.out.println("이름이 같은가: " + a.getName().equals(b.getName()));
        System.out.println("같은 클래스인가: " + (a == b));

        Method incA = a.getMethod("increment");
        Method incB = b.getMethod("increment");
        incA.invoke(null);
        incA.invoke(null);
        System.out.println("A의 count: " + incA.invoke(null));
        System.out.println("B의 count: " + incB.invoke(null));

        // 앱 클래스 로더가 읽은 Counter 로 형 변환하면 이름이 같아도 실패한다.
        Object fromA = a.newInstance();
        Counter mine = (Counter) fromA;
        System.out.println(mine);
    }
}
