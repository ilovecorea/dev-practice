package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// 글의 "MailSender 를 주입받아 반환값을 출력해 보니" 에 해당하는 코드. 글에는 코드가 실리지 않아 새로 적었다.
@Component
public class MailPrintRunner implements CommandLineRunner {

	private final MailSender mailSender;

	public MailPrintRunner(MailSender mailSender) {
		this.mailSender = mailSender;
	}

	@Override
	public void run(String... args) {
		System.out.println("mail = " + mailSender.send());
	}
}
