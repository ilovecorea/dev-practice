package com.example.demo.report;

import org.springframework.stereotype.Service;

// 싱글톤 빈. 처음 주입된 TraceId 하나를 계속 쓴다.
@Service
public class ReportService {

	private final TraceId traceId;

	public ReportService(TraceId traceId) {
		this.traceId = traceId;
	}

	public String traceId() {
		return traceId.value();
	}
}
