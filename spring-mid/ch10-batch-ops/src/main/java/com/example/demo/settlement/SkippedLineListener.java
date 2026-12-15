package com.example.demo.settlement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;

// 읽다가 건너뛴 줄의 줄 번호와 내용을 로그로 남긴다. 건너뛴 줄은 정산되지 않으므로 운영자가 따로 처리한다.
public class SkippedLineListener implements SkipListener<OrderLine, Settlement> {

	private static final Logger log = LoggerFactory.getLogger(SkippedLineListener.class);

	@Override
	public void onSkipInRead(Throwable t) {
		if (t instanceof FlatFileParseException e) {
			log.warn("건너뜀 줄={} 내용={}", e.getLineNumber(), e.getInput());
		}
	}
}
