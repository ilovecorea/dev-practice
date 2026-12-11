package com.example.javamid.ch05;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

/**
 * 중급 5편 "복사, 이동, 삭제의 예외" 절.
 * Files 의 메서드는 대상 파일이 이미 있거나, 원본이 없거나, 지울 폴더가 비어 있지 않으면 예외를 던진다.
 *  - copy: 대상이 이미 있으면 FileAlreadyExistsException. 덮어쓰려면 REPLACE_EXISTING 을 넘긴다.
 *  - delete: 비어 있지 않은 폴더는 DirectoryNotEmptyException.
 *  - deleteIfExists: 파일이 없으면 예외 없이 false 를 반환한다. a.txt 는 앞에서 c.txt 로 옮겼으므로 false 다.
 * 이 예제는 work 폴더가 없는 상태에서 시작해야 "createDirectory: OK" 가 나온다.
 */
public class CopyMoveDelete {
    /** IOException 을 던질 수 있는 파일 연산. 표준 함수형 인터페이스에는 throws 선언이 없어 따로 만들었다. */
    @FunctionalInterface
    interface IoAction {
        void run() throws IOException;
    }

    /** 연산을 실행하고, 성공하면 OK 를, IOException 을 잡으면 예외 이름과 메시지를 출력한다. 글에는 설명만 있다. */
    static void tryIt(String label, IoAction action) {
        try {
            action.run();
            System.out.println(label + ": OK");
        } catch (IOException e) {
            System.out.println(label + ": " + e.getClass().getSimpleName() + " " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {
        Work.clean();
        try {
            Path dir = Paths.get("work");
            Path a = dir.resolve("a.txt");
            Path b = dir.resolve("b.txt");
            tryIt("readAllLines", () -> Files.readAllLines(dir.resolve("none.txt")));
            tryIt("createDirectory", () -> Files.createDirectory(dir));
            tryIt("write a", () -> Files.write(a, Arrays.asList("A")));
            tryIt("write b", () -> Files.write(b, Arrays.asList("B")));
            tryIt("copy", () -> Files.copy(a, b));
            tryIt("copy REPLACE_EXISTING", () -> Files.copy(a, b, StandardCopyOption.REPLACE_EXISTING));
            tryIt("move", () -> Files.move(a, dir.resolve("c.txt")));
            tryIt("delete dir", () -> Files.delete(dir));
            System.out.println("deleteIfExists: " + Files.deleteIfExists(a));
        } finally {
            Work.clean();
        }
    }
}
