package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// 글의 "notice = NoticeProperties[...]" 출력을 만드는 코드. 글에는 코드가 실리지 않아 새로 적었다.
@Component
public class NoticePrintRunner implements CommandLineRunner {

	private final NoticeProperties notice;

	public NoticePrintRunner(NoticeProperties notice) {
		this.notice = notice;
	}

	@Override
	public void run(String... args) {
		System.out.println("notice = " + notice);
	}
}
