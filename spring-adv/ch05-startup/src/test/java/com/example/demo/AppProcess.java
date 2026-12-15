package com.example.demo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.springframework.test.util.TestSocketUtils;

/**
 * 앱을 테스트와 다른 JVM 프로세스로 띄운다. 글의 java -jar 실행과 같다.
 * -Dspring.aot.enabled=true 같은 JVM 옵션은 테스트 JVM 전체에 영향을 주므로, 앱을 따로 띄워 확인한다.
 */
final class AppProcess implements AutoCloseable {

	final int port = TestSocketUtils.findAvailableTcpPort();

	private final Process process;

	private final Path log;

	AppProcess(List<String> jvmArgs, String... args) throws IOException, InterruptedException {
		this.log = Files.createTempFile("app", ".log");
		List<String> command = new ArrayList<>();
		command.add(ProcessHandle.current().info().command().orElse("java"));
		command.addAll(jvmArgs);
		command.add("-cp");
		command.add(System.getProperty("java.class.path"));
		command.add(DemoApplication.class.getName());
		command.add("--server.port=" + this.port);
		command.addAll(List.of(args));
		this.process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(this.log.toFile()).start();
		// 시작 로그(Started DemoApplication)가 나올 때까지 최대 60초 기다린다.
		long deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos();
		while (!output().contains("Started DemoApplication")) {
			if (!this.process.isAlive() || System.nanoTime() > deadline) {
				throw new IllegalStateException("앱이 시작되지 않았습니다:\n" + output());
			}
			Thread.sleep(200);
		}
	}

	String output() throws IOException {
		return Files.readString(this.log);
	}

	@Override
	public void close() throws IOException, InterruptedException {
		this.process.destroy();
		this.process.waitFor();
		new File(this.log.toString()).delete();
	}

}
