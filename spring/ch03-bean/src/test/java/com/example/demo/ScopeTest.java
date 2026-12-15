package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.demo.report.ReportService;
import com.example.demo.report.TraceId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

// 3편 "싱글톤과 프로토타입"
@SpringBootTest
class ScopeTest {

	@Autowired
	ApplicationContext context;

	@Autowired
	ReportService reportService;

	@Test
	void getBean을_부를_때마다_새_TraceId가_만들어진다() {
		String first = context.getBean(TraceId.class).value();
		String second = context.getBean(TraceId.class).value();
		System.out.println("getBean x2: " + first + ", " + second);
		assertThat(first).isNotEqualTo(second);
	}

	@Test
	void 싱글톤에_주입된_TraceId는_하나로_고정된다() {
		String first = reportService.traceId();
		String second = reportService.traceId();
		System.out.println("service x2: " + first + ", " + second);
		assertThat(first).isEqualTo(second);
	}
}
