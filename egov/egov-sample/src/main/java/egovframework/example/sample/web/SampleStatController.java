package egovframework.example.sample.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import egovframework.example.sample.service.SampleStatService;
import lombok.RequiredArgsConstructor;

/**
 * 10편: Controller 는 Mapper 가 아니라 Service 인터페이스를 주입받는다.
 * Mapper 를 직접 주입받으면 점검 서버는 "injects a DAO/Dao/Mapper type" 으로 실패를 판정한다.
 */
@RestController
@RequiredArgsConstructor
public class SampleStatController {

	private final SampleStatService sampleStatService;

	@GetMapping("/sample/count.do")
	public int count() {
		return sampleStatService.countSamples();
	}

}
