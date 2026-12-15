package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

// 4편 "자동 구성 후보": jar 마다 목록 파일(AutoConfiguration.imports)에 적힌 자동 구성 클래스 수를 센다.
// 글은 실행 jar 를 풀어 셌고, 여기서는 테스트 클래스패스에서 같은 파일을 읽는다.
class AutoConfigCandidatesTest {

	static final String IMPORTS = "META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports";

	@Test
	void 웹_스타터_jar별_자동_구성_후보_수() throws Exception {
		Map<String, Long> counts = new TreeMap<>();
		for (URL url : Collections.list(getClass().getClassLoader().getResources(IMPORTS))) {
			String path = url.toString();
			if (!path.contains("!/")) {
				continue; // jar 가 아닌 곳(이 프로젝트의 GreetingAutoConfiguration 목록 파일)은 건너뛴다.
			}
			String jar = path.substring(0, path.indexOf("!/"));
			jar = jar.substring(jar.lastIndexOf('/') + 1);
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream(), StandardCharsets.UTF_8))) {
				counts.put(jar, reader.lines().map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).count());
			}
		}
		counts.forEach((jar, n) -> System.out.println(jar + " " + n));

		// 글의 출력과 같은 줄. 이 프로젝트는 JDBC, Flyway 스타터도 넣었으므로 jar 가 더 있다.
		assertThat(counts).containsEntry("spring-boot-autoconfigure-4.2.0.jar", 12L)
			.containsEntry("spring-boot-http-converter-4.2.0.jar", 1L)
			.containsEntry("spring-boot-jackson-4.2.0.jar", 1L)
			.containsEntry("spring-boot-servlet-4.2.0.jar", 5L)
			.containsEntry("spring-boot-tomcat-4.2.0.jar", 5L)
			.containsEntry("spring-boot-webmvc-4.2.0.jar", 6L);
	}
}
