// 실행 중인 JVM의 버전 정보를 시스템 프로퍼티로 읽는다.
public class VersionInfo {
    public static void main(String[] args) {
        String[] keys = {
            "java.version", "java.runtime.version", "java.vm.version",
            "java.specification.version", "java.class.version",
            "java.vendor", "java.vm.name", "java.home", "os.arch"
        };
        for (String key : keys) {
            System.out.println(key + " = " + System.getProperty(key));
        }
    }
}
