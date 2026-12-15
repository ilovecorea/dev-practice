package com.example.build;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GreetingTest {

	@Test
	public void trimsName() {
		assertEquals("hello, eclipse", new Greeting().hello("  eclipse  "));
	}

	@Test
	public void blankNameGivesPlainHello() {
		assertEquals("hello", new Greeting().hello("   "));
	}
}
