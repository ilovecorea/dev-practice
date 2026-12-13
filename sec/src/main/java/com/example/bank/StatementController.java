package com.example.bank;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.HtmlUtils;

@RestController
public class StatementController {
    private static final Path BASE = Paths.get("statements").toAbsolutePath().normalize();
    // 거래내역 파일 이름 형식: 로그인 ID-연월 6자리.txt (예: kim01-202612.txt)
    private static final Pattern FILE_NAME = Pattern.compile("[a-z0-9]{4,20}-[0-9]{6}\\.txt");

    @GetMapping("/statements")
    public String statement(@RequestParam String file, HttpSession session) throws IOException {
        // 3편 조치 1: 정해진 형식의 파일 이름만 받는다. /, \, .. 은 이 형식에 들어갈 수 없다.
        if (!FILE_NAME.matcher(file).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file 형식이 맞지 않습니다.");
        }
        // 4편 조치: 파일 이름이 로그인한 고객의 ID로 시작하지 않으면 거부한다.
        String loginId = (String) session.getAttribute("loginId");
        if (!file.startsWith(loginId + "-")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 거래내역만 조회할 수 있습니다.");
        }
        // 3편 조치 2: 합친 경로가 statements 폴더 안에 있는지 한 번 더 확인한다.
        Path path = BASE.resolve(file).normalize();
        if (!path.startsWith(BASE)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file 경로가 맞지 않습니다.");
        }
        return Files.readString(path);
    }

    @GetMapping(value = "/hello", produces = "text/html;charset=UTF-8")
    public String hello(@RequestParam String name) {
        // 3편 조치: HTML에 넣기 전에 < > & " ' 를 문자 참조로 바꾼다.
        return "<p>안녕하세요, " + HtmlUtils.htmlEscape(name) + " 님</p>";
    }
}
