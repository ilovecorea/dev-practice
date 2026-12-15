package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 가상 스레드를 켜지 않은 기본 상태. 요청은 Tomcat 스레드 풀(http-nio-포트-exec-N)이 처리한다.
 */
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PlatformThreadTests {

	@LocalServerPort
	int port;

	@Test
	void requestRunsOnTomcatThread(CapturedOutput output) throws Exception {
		String thread = Http.get(this.port, "/thread").body();
		// 글처럼 포트를 정해 띄우면 http-nio-8083-exec-1 이다. 무작위 포트(0)로 띄우면 포트 자리에 auto-1 이 들어간다.
		assertThat(thread).matches("Thread\\[#\\d+,http-nio-[^,]+-exec-\\d+,5,main\\]");
		assertThat(output).contains("LoadController       : virtual=false");
	}

	@Test
	void cpuEndpointReturnsNumber() throws Exception {
		assertThat(Http.get(this.port, "/cpu").body()).matches("\\d+");
	}

}
