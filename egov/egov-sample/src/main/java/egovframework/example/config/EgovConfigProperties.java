package egovframework.example.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.egovframe.rte.fdl.property.impl.EgovPropertyServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 프로퍼티 서비스 설정 (페이징 기본값)
 */
@Configuration
public class EgovConfigProperties {

	@Bean(destroyMethod="destroy")
	EgovPropertyServiceImpl propertiesService() {
		Map<String, String> properties = new HashMap<>();
		properties.put("pageUnit", "10");
		properties.put("pageSize", "10");

		EgovPropertyServiceImpl egovPropertyServiceImpl = new EgovPropertyServiceImpl();
		egovPropertyServiceImpl.setProperties(properties);
		// 7편: 설정값이 많으면 프로퍼티 파일로 분리해 읽는다
		egovPropertyServiceImpl.setExtFileName(Set.of("classpath:egovframework/props/sample.properties"));
		return egovPropertyServiceImpl;
	}

}
