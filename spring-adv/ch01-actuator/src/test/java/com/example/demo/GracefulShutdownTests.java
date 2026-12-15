package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 「정상 종료와 preStop」 절. 처리 중인 요청은 마치고, 새 요청은 받지 않은 뒤 종료하는지 확인한다.
 * 종료 신호(SIGTERM) 대신 애플리케이션 컨텍스트를 닫는다. 둘 다 같은 종료 절차를 탄다.
 */
@ExtendWith(OutputCaptureExtension.class)
class GracefulShutdownTests {

	@Test
	void inFlightRequestCompletesDuringShutdown(CapturedOutput output) throws Exception {
		// 시작할 때 DB 에 연결하지 않으므로 DB 없이 띄운다. 포트는 무작위로 받는다.
		ConfigurableApplicationContext context = new SpringApplicationBuilder(DemoApplication.class)
			.run("--server.port=0");
		int port = ((WebServerApplicationContext) context).getWebServer().getPort();

		// 5초 걸리는 요청을 보내 두고 1초 뒤에 종료를 시작한다.
		CompletableFuture<HttpResponse<String>> slow = CompletableFuture.supplyAsync(() -> {
			try {
				return Http.get(port, "/slow");
			}
			catch (Exception ex) {
				throw new IllegalStateException(ex);
			}
		});
		Thread.sleep(1000);
		CompletableFuture<Void> shutdown = CompletableFuture.runAsync(context::close);
		Thread.sleep(1000);

		// 종료가 시작되면 새 요청은 연결되지 않는다(글의 "new 000").
		assertThatExceptionOfType(IOException.class).isThrownBy(() -> Http.get(port, "/actuator/health"));

		// 처리 중이던 요청은 끝까지 처리된다(글의 "done 200").
		HttpResponse<String> response = slow.get(10, TimeUnit.SECONDS);
		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).isEqualTo("done");
		shutdown.get(10, TimeUnit.SECONDS);

		assertThat(output).contains("Commencing graceful shutdown. Waiting for active requests to complete")
			.contains("Graceful shutdown complete");
	}

}
