package com.example.hello;

import java.util.Arrays;
import java.util.List;

public class Hello {

	public static void main(String[] args) {
		List<String> keys = Arrays.asList("java.version", "java.home");
		keys.forEach(key -> System.out.println(key + " = " + System.getProperty(key)));
	}
}
