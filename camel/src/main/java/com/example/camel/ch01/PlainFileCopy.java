package com.example.camel.ch01;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

// work/ch01/in 의 *.txt 를 읽어 대문자로 바꾸고 work/ch01/out 에 쓴다(Camel 없음).
public class PlainFileCopy {

    public static void main(String[] args) throws Exception {
        Path in = Files.createDirectories(Paths.get("work/ch01/in"));
        Path out = Files.createDirectories(Paths.get("work/ch01/out"));
        Path done = Files.createDirectories(in.resolve(".done"));
        Files.write(in.resolve("a.txt"), "deposit 1000".getBytes(StandardCharsets.UTF_8));

        for (int i = 0; i < 3; i++) {                        // 실제로는 끝없이 반복한다
            try (DirectoryStream<Path> files = Files.newDirectoryStream(in, "*.txt")) {
                for (Path file : files) {
                    try {
                        handle(file, out, done);
                    } catch (IOException e) {                // 한 파일의 실패로 멈추지 않게
                        System.out.println("실패 " + file + " " + e);
                    }
                }
            }
            Thread.sleep(500);
        }
    }

    static void handle(Path file, Path out, Path done) throws IOException {
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        String result = text.toUpperCase();
        // 받는 쪽이 쓰는 중인 파일을 읽지 않게 임시 이름으로 쓰고 이름을 바꾼다.
        Path tmp = out.resolve(file.getFileName() + ".tmp");
        Files.write(tmp, result.getBytes(StandardCharsets.UTF_8));
        Files.move(tmp, out.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
        // 다시 읽지 않게 처리한 파일을 옮긴다.
        Files.move(file, done.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("처리 " + file.getFileName() + " -> " + result);
    }
}
