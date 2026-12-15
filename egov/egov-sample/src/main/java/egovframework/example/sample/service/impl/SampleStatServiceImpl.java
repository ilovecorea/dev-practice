package egovframework.example.sample.service.impl;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import egovframework.example.sample.service.SampleStatService;
import egovframework.example.sample.service.SampleVO;
import lombok.RequiredArgsConstructor;

/**
 * 10편: 점검 서버가 통과로 판정하도록 EgovAbstractServiceImpl 을 상속한 구현 클래스.
 * 상속을 빼면 점검 서버는 "missing extends EgovAbstractServiceImpl" 로 실패를 판정한다.
 */
@Service
@RequiredArgsConstructor
public class SampleStatServiceImpl extends EgovAbstractServiceImpl implements SampleStatService {

	private final SampleMapper sampleMapper;

	@Override
	public int countSamples() {
		return sampleMapper.selectSampleListTotCnt(new SampleVO());
	}

}
