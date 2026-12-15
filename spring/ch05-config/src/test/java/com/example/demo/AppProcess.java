package com.example.demo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

// java -jar app.jar 처럼 애플리케이션을 별도 프로세스로 실행하고 출력을 돌려준다.
// 실행 폴더(workDir)를 정할 수 있어, jar 밖 설정 파일(./application.properties 등)의 우선순위를 확인할 수 있다.
// 테스트 클래스패스의 src/main/resources 가 글의 "jar 안" 설정 파일 역할을 한다.
final class AppProcess {

	record Result(int exitCode, String output) {

		// "greeting = ..." 줄의 값
		String greeting() {
			return output.lines().filter(l -> l.startsWith("greeting = "))
				.map(l -> l.substring("greeting = ".length())).findFirst().orElse(null);
		}
	}

	private AppProcess() {
	}

	static Result run(Path workDir, Map<String, String> env, List<String> jvmArgs, String... args)
			throws IOException, InterruptedException {
		// Maven Surefire 는 클래스패스를 surefire.test.class.path 에 담는다.
		String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
		List<String> command = new ArrayList<>();
		command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
		command.add("-Dfile.encoding=UTF-8");
		command.add("-Dstdout.encoding=UTF-8");
		// 웹 서버를 띄우지 않고, 출력만 하고 끝나게 한다.
		command.add("-Dspring.main.web-application-type=none");
		command.add("-Dspring.main.banner-mode=off");
		command.addAll(jvmArgs);
		command.add("-cp");
		command.add(classpath);
		command.add(DemoApplication.class.getName());
		command.addAll(List.of(args));

		ProcessBuilder builder = new ProcessBuilder(command).directory(workDir.toFile()).redirectErrorStream(true);
		// 글의 실습 환경과 상관없이 같은 결과가 나오게, 이 테스트가 다루는 환경 변수를 지운다.
		builder.environment().keySet().removeIf(k -> k.startsWith("APP_") || k.startsWith("NOTICE_") || k.startsWith("SPRING_"));
		builder.environment().putAll(env);
		Process process = builder.start();
		String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		if (!process.waitFor(60, TimeUnit.SECONDS)) {
			process.destroyForcibly();
			throw new IllegalStateException("애플리케이션이 끝나지 않았습니다\n" + output);
		}
		return new Result(process.exitValue(), output);
	}

	static Result run(Path workDir, String... args) throws IOException, InterruptedException {
		return run(workDir, Map.of(), List.of(), args);
	}
}
