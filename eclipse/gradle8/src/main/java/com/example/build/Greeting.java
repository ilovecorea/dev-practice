package com.example.build;

import org.apache.commons.lang3.StringUtils;

/** 이름 앞뒤의 공백을 지우고 인사말을 만든다. */
public class Greeting {

	public String hello(String name) {
		String trimmed = StringUtils.trimToEmpty(name);
		if (trimmed.isEmpty()) {
			return "hello";
		}
		return "hello, " + trimmed;
	}

	public static void main(String[] args) {
		System.out.println(new Greeting().hello("  eclipse  "));
		System.out.println("java.version = " + System.getProperty("java.version"));
	}
}
