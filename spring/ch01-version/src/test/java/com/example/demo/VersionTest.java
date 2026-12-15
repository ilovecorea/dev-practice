package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootVersion;
import org.springframework.core.SpringVersion;

// 1편 "프로젝트의 Spring Boot 버전 확인하기": 빌드에 들어간 버전을 코드에서 확인한다.
class VersionTest {

	@Test
	void Spring_Boot는_4_2_0이다() {
		// 매니페스트의 Spring-Boot-Version 과 같은 값이다.
		assertThat(SpringBootVersion.getVersion()).isEqualTo("4.2.0");
	}

	@Test
	void Spring_Boot_4_2_0은_Spring_Framework_7_1_0을_쓴다() {
		// 글의 dependencyInsight, dependency:tree 출력에 나온 spring-core 버전이다.
		assertThat(SpringVersion.getVersion()).isEqualTo("7.1.0");
	}

	@Test
	void 실행한_Java는_25다() {
		assertThat(Runtime.version().feature()).isEqualTo(25);
	}
}
