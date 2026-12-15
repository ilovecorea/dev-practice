package com.example.demo.web;

import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;

// 네이티브 이미지에 플러그인 클래스와 생성자를 포함하는 힌트
class PluginHints implements RuntimeHintsRegistrar {

	@Override
	public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
		hints.reflection().registerType(TypeReference.of("com.example.demo.plugin.Hello"),
				MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS);
	}
}
