package egovframework.example.config;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import org.egovframe.rte.fdl.idgnr.EgovIdGnrService;
import org.egovframe.rte.fdl.idgnr.impl.EgovTableIdGnrServiceImpl;
import org.egovframe.rte.fdl.idgnr.impl.EgovUuidV7GnrServiceImpl;
import org.egovframe.rte.fdl.idgnr.impl.strategy.EgovIdGnrStrategyImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

/**
 * 7편: 테이블 방식 ID 생성 서비스의 블록 단위 할당과 UUID 버전 7.
 * IDS 테이블 값을 바꾸므로, 다른 테스트에 영향을 주지 않게 끝난 뒤 컨텍스트를 버린다.
 */
@SpringBootTest
@DirtiesContext
class IdGenerationTest {

	@Autowired
	EgovIdGnrService egovIdGnrService;

	@Autowired
	@Qualifier("dataSource")
	DataSource dataSource;

	@Autowired
	EgovIdGnrStrategyImpl mixPrefixSample;

	@Autowired
	ApplicationContext context;

	@Test
	void blockAllocation() throws Exception {
		JdbcTemplate jdbc = new JdbcTemplate(dataSource);
		String sql = "SELECT NEXT_ID FROM IDS WHERE TABLE_NAME = 'SAMPLE'";

		// 같은 데이터베이스를 쓰는 다른 서버처럼 같은 설정으로 서비스를 하나 더 만든다
		EgovTableIdGnrServiceImpl second = new EgovTableIdGnrServiceImpl();
		second.setDataSource(dataSource);
		second.setStrategy(mixPrefixSample);
		second.setBlockSize(10);
		second.setTable("IDS");
		second.setTableName("SAMPLE");
		// Spring Bean 처럼 초기화한다(ApplicationContext 주입과 afterPropertiesSet 호출)
		context.getAutowireCapableBeanFactory().initializeBean(second, "secondIdGnrService");

		long before = jdbc.queryForObject(sql, Long.class);
		System.out.println("before NEXT_ID=" + before);
		for (int i = 0; i < 3; i++) {
			System.out.println("id=" + egovIdGnrService.getNextStringId());
		}
		long after = jdbc.queryForObject(sql, Long.class);
		System.out.println("after NEXT_ID=" + after);
		String secondId = second.getNextStringId();
		System.out.println("second id=" + secondId);
		long fin = jdbc.queryForObject(sql, Long.class);
		System.out.println("final NEXT_ID=" + fin);

		// 첫 서비스가 10개 블록을 받아 NEXT_ID 가 10 올랐고, 두 번째 서비스는 그다음 블록부터 받는다
		assertThat(after).isEqualTo(before + 10);
		assertThat(secondId).isEqualTo(String.format("SAMPLE-%05d", after));
		assertThat(fin).isEqualTo(after + 10);
	}

	@Test
	void uuidV7() throws Exception {
		EgovUuidV7GnrServiceImpl v7 = new EgovUuidV7GnrServiceImpl();
		for (int i = 0; i < 3; i++) {
			String id = v7.getNextStringId();
			System.out.println("v7=" + id);
			// 버전 자리(세 번째 묶음의 첫 글자)가 7 이다
			assertThat(id.charAt(14)).isEqualTo('7');
		}
	}
}
