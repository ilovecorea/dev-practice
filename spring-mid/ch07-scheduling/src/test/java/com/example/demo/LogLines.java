package com.example.demo;

import java.time.LocalTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// application.yaml 의 로그 형식(시각, 수준, [스레드], [requestId], 로거 : 메시지)으로 출력된 줄을 읽는다.
record LogLines(List<Line> lines) {

	static final Pattern LINE = Pattern
		.compile("^(\\d{2}:\\d{2}:\\d{2}\\.\\d{3}) (\\S+)\\s+\\[\\s*([^\\]]*)\\] \\[([^\\]]*)\\] (\\S+)\\s+: (.*)$");

	record Line(LocalTime time, String level, String thread, String requestId, String message) {
	}

	static LogLines of(String output) {
		return new LogLines(output.lines().map(LINE::matcher).filter(Matcher::matches)
			.map((m) -> new Line(LocalTime.parse(m.group(1)), m.group(2), m.group(3), m.group(4), m.group(6)))
			.toList());
	}

	List<Line> containing(String text) {
		return lines.stream().filter((line) -> line.message().contains(text)).toList();
	}

	Line first(String text) {
		return containing(text).getFirst();
	}
}
