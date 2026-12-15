package egovframework.example.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.egovframe.rte.fdl.property.EgovPropertyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 7편: 프로퍼티 서비스로 코드에 적은 값과 프로퍼티 파일의 값을 읽는다.
 */
@SpringBootTest
class PropertyServiceTest {

	@Autowired
	EgovPropertyService propertiesService;

	@Test
	void readProperties() {
		System.out.println("pageUnit=" + propertiesService.getInt("pageUnit"));
		System.out.println("file.maxSize=" + propertiesService.getString("file.maxSize"));
		System.out.println("file.allowExt=" + Arrays.toString(propertiesService.getStringArray("file.allowExt")));
		// application.properties 의 값은 프로퍼티 서비스로 읽을 수 없으므로 기본값이 나온다
		System.out.println("server.port=" + propertiesService.getString("server.port", "(없음)"));

		assertThat(propertiesService.getInt("pageUnit")).isEqualTo(10);
		assertThat(propertiesService.getStringArray("file.allowExt")).containsExactly("jpg", "png", "pdf");
		assertThat(propertiesService.getString("server.port", "(없음)")).isEqualTo("(없음)");
	}
}
