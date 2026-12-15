package com.example.demo.web;

import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// 「런타임 힌트 등록」 절: PluginHints 를 가져와 네이티브 이미지에 Hello 클래스를 포함한다.
// 이 어노테이션을 지우고 nativeCompile 하면 /plugin 이 ClassNotFoundException 으로 500 을 돌려준다.
@RestController
@ImportRuntimeHints(PluginHints.class)
class PluginController {

	// 요청으로 받은 클래스 이름으로 객체를 만들어 실행한다
	@GetMapping("/plugin")
	String plugin(@RequestParam String name) throws Exception {
		Class<?> type = Class.forName("com.example.demo.plugin." + name);
		Runnable task = (Runnable) type.getDeclaredConstructor().newInstance();
		task.run();
		return type.getSimpleName() + " 실행";
	}
}
