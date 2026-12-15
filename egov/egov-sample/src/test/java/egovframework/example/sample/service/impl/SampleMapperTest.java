package egovframework.example.sample.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import egovframework.example.sample.service.SampleVO;

/**
 * 5편: Mapper 테스트. @Transactional 이 있으므로 테스트에서 넣은 데이터는 끝난 뒤 롤백된다.
 */
@SpringBootTest
@Transactional
class SampleMapperTest {

	@Autowired
	SampleMapper sampleMapper;

	@Test
	void searchByUseYn() {
		SampleVO vo = new SampleVO();
		vo.setId("SAMPLE-90001");
		vo.setName("미사용 게시물");
		vo.setDescription("USE_YN 검색 실습");
		vo.setUseYn("N");
		vo.setRegUser("tester");
		sampleMapper.insertSample(vo);

		SampleVO cond = new SampleVO();
		cond.setSearchUseYn("N");
		assertThat(sampleMapper.selectSampleListTotCnt(cond)).isEqualTo(1);
	}

	@Test
	void statsAsEgovMap() {
		List<EgovMap> stats = sampleMapper.selectUseYnStats();
		System.out.println("stats=" + stats);
		assertThat(stats.get(0).get("useYn")).isEqualTo("Y");
		assertThat(stats.get(0).get("sampleCount")).isEqualTo(114L);
	}
}
