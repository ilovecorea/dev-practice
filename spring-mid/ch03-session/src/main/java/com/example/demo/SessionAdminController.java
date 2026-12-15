package com.example.demo;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

// 사용자별 세션을 조회하고 지운다. FindByIndexNameSessionRepository 빈은
// spring.session.data.redis.repository-type: indexed 일 때만 등록된다.
@RestController
public class SessionAdminController {

	private final FindByIndexNameSessionRepository<? extends Session> sessions;

	public SessionAdminController(FindByIndexNameSessionRepository<? extends Session> sessions) {
		this.sessions = sessions;
	}

	@GetMapping("/admin/sessions/{username}")
	public Map<String, String> list(@PathVariable String username) {
		Map<String, String> result = new TreeMap<>();
		sessions.findByPrincipalName(username)
			.forEach((id, session) -> result.put(id, session.getLastAccessedTime().toString()));
		return result;
	}

	// 사용자의 세션을 모두 지우면 그 사용자는 모든 서버에서 로그아웃된다.
	@DeleteMapping("/admin/sessions/{username}")
	public Map<String, Integer> expire(@PathVariable String username) {
		var found = sessions.findByPrincipalName(username);
		found.keySet().forEach(sessions::deleteById);
		return Map.of("deleted", found.size());
	}
}
