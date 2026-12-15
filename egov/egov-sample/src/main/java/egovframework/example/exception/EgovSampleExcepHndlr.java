package egovframework.example.exception;

import org.egovframe.rte.fdl.cmmn.exception.handler.ExceptionHandler;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EgovSampleExcepHndlr implements ExceptionHandler {

	@Override
	public void occur(Exception ex, String packageName) {
		// 7편: 템플릿은 DEBUG 로그 한 줄만 남긴다. 실습에서는 WARN 로그로 바꿨다
		log.warn("업무 예외 처리: package={}, message={}", packageName, ex.getMessage());
	}

}
