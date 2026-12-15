package egovframework.example.sample.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import egovframework.example.sample.service.SampleVO;

/**
 * 4편: DAO 클래스 방식으로 등록하고 조회해도 같은 SQL 이 실행되는지 확인한다.
 */
@SpringBootTest
@Transactional
class SampleDAOTest {

	@Autowired
	SampleDAO sampleDAO;

	@Test
	void insertAndSelectWithDao() {
		int before = sampleDAO.selectSampleListTotCnt(new SampleVO());

		SampleVO vo = new SampleVO();
		vo.setId("SAMPLE-90002");
		vo.setName("DAO 실습");
		vo.setDescription("EgovAbstractMapper로 등록");
		vo.setUseYn("Y");
		vo.setRegUser("tester");
		assertThat(sampleDAO.insertSample(vo)).isEqualTo(1);

		assertThat(sampleDAO.selectSampleListTotCnt(new SampleVO())).isEqualTo(before + 1);
		assertThat(sampleDAO.selectSample(vo).getName()).isEqualTo("DAO 실습");
	}
}
