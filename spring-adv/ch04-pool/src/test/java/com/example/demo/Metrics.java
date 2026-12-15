package com.example.demo;

import java.util.List;
import java.util.Map;

import com.jayway.jsonpath.JsonPath;

/**
 * /actuator/metrics 응답에서 값을 꺼내는 도우미. 글의 jq 명령과 같은 값을 꺼낸다.
 */
final class Metrics {

	private Metrics() {
	}

	// curl -s localhost:8083/actuator/metrics | jq -r '.names[]'
	static List<String> names(int port) throws Exception {
		return JsonPath.read(Http.get(port, "/actuator/metrics").body(), "$.names");
	}

	// curl -s localhost:8083/actuator/metrics/<이름> | jq -c '[.measurements[]|{(.statistic):.value}]|add'
	static double value(int port, String name, String statistic) throws Exception {
		List<Map<String, Object>> measurements = JsonPath.read(Http.get(port, "/actuator/metrics/" + name).body(),
				"$.measurements");
		return measurements.stream()
			.filter(m -> statistic.equals(m.get("statistic")))
			.map(m -> ((Number) m.get("value")).doubleValue())
			.findFirst()
			.orElseThrow();
	}

}
