package egovframework.example.sample.service.impl;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.EgovAbstractMapper;
import org.springframework.stereotype.Repository;

import egovframework.example.sample.service.SampleVO;

/**
 * 4편: SampleMapper 와 같은 일을 하는 DAO 클래스 방식.
 * EgovAbstractMapper 는 이름이 sqlSession 인 SqlSessionFactory Bean 을 주입받는다.
 *
 * 앱 코드(src/main)는 Mapper 인터페이스 방식을 그대로 쓰고, 이 클래스는 테스트 폴더에 두었다.
 * 10편의 점검 서버가 src/main 의 Controller, Service, Mapper 3개만 판정하도록 하기 위해서다.
 * 4편처럼 Service 가 DAO 를 호출하게 하려면 이 파일을 src/main 의 같은 패키지로 옮기고,
 * EgovSampleServiceImpl 의 필드를 private final SampleDAO sampleDAO; 로 바꾼다.
 */
@Repository("sampleDAO")
public class SampleDAO extends EgovAbstractMapper {

	private static final String NS = "egovframework.example.sample.service.impl.SampleMapper.";

	public int insertSample(SampleVO vo) {
		return insert(NS + "insertSample", vo);
	}

	public SampleVO selectSample(SampleVO vo) {
		return selectOne(NS + "selectSample", vo);
	}

	public List<SampleVO> selectSampleList(SampleVO vo) {
		return selectList(NS + "selectSampleList", vo);
	}

	public int selectSampleListTotCnt(SampleVO vo) {
		return selectOne(NS + "selectSampleListTotCnt", vo);
	}
}
