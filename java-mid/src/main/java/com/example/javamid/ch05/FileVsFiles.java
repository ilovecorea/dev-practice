package com.example.javamid.ch05;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * 중급 5편 "File과 Path의 차이" 절.
 * 없는 파일을 지울 때 File.delete 는 false 만 반환해 원인을 알 수 없다.
 * Files.delete 는 원인에 맞는 예외(NoSuchFileException)를 던진다.
 */
public class FileVsFiles {
    public static void main(String[] args) throws IOException {
        Work.clean();
        try {
            File f = new File("work/none.txt");
            System.out.println("File.delete: " + f.delete());
            try {
                Files.delete(f.toPath());
            } catch (IOException e) {
                System.out.println("Files.delete: " + e.getClass().getSimpleName() + " " + e.getMessage());
            }
        } finally {
            Work.clean();
        }
    }
}
