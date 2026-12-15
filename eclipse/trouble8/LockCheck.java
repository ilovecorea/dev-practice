import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * 워크스페이스를 다른 이클립스가 쓰고 있는지 확인한다.
 * 이클립스는 워크스페이스의 .metadata/.lock 파일에 운영체제 파일 잠금을 건다.
 * 사용법: java LockCheck.java <워크스페이스 경로>   (Java 11 이상에서 소스 파일을 바로 실행)
 */
public class LockCheck {
    public static void main(String[] args) throws Exception {
        Path lock = Paths.get(args[0], ".metadata", ".lock");
        if (!Files.exists(lock)) {
            System.out.println(".lock 파일이 없습니다: " + lock);
            return;
        }
        try (FileChannel ch = FileChannel.open(lock, StandardOpenOption.WRITE)) {
            FileLock l = ch.tryLock();
            if (l == null) {
                System.out.println("다른 프로세스가 잠금을 걸고 있습니다: " + lock);
            } else {
                l.release();
                System.out.println("잠금을 건 프로세스가 없습니다. 남은 .lock 파일은 무시해도 됩니다: " + lock);
            }
        }
    }
}
