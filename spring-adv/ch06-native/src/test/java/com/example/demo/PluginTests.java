package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;

import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.TypeReference;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.core.annotation.AnnotationUtils;

/**
 * 「리플렉션과 런타임 힌트」 절. 네이티브 빌드 없이 확인할 수 있는 두 가지를 본다.
 * 네이티브 실행 파일에서 /plugin 이 200 을 돌려주는지는 nativeCompile 로 만든 파일로 직접 확인한다.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PluginTests {

	@LocalServerPort
	int port;

	@Test
	void pluginRunsOnJvm() throws Exception {
		// JVM 에서는 힌트 없이도 이름으로 클래스를 찾는다.
		HttpResponse<String> response = Http.get(this.port, "/plugin?name=Hello");
		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).isEqualTo("Hello 실행");
	}

	@Test
	void hintsRegisterPluginConstructor() throws Exception {
		// PluginController 에 붙인 @ImportRuntimeHints 가 가리키는 등록기를 실행해 힌트를 모은다.
		Class<?> controller = Class.forName("com.example.demo.web.PluginController");
		ImportRuntimeHints imported = AnnotationUtils.findAnnotation(controller, ImportRuntimeHints.class);
		assertThat(imported).isNotNull();
		RuntimeHints hints = new RuntimeHints();
		for (Class<?> registrar : imported.value()) {
			var constructor = registrar.getDeclaredConstructor();
			constructor.setAccessible(true);
			((org.springframework.aot.hint.RuntimeHintsRegistrar) constructor.newInstance()).registerHints(hints,
					getClass().getClassLoader());
		}
		// Hello 클래스의 public 생성자를 리플렉션으로 호출할 수 있다는 힌트가 들어 있어야 한다.
		assertThat(RuntimeHintsPredicates.reflection()
			.onType(TypeReference.of("com.example.demo.plugin.Hello"))
			.withMemberCategory(MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS)).accepts(hints);
	}

}
