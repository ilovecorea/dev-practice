package com.example.demo;

import javax.sql.DataSource;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

// JdbcUserDetailsManager 는 users, authorities 테이블에서 사용자와 권한을 읽는다.
// SecurityConfig 와 다른 클래스로 나눠 두어, @WebMvcTest 보안 테스트에는 DB 가 필요 없다.
@Configuration
public class UserConfig {

	@Bean
	JdbcUserDetailsManager userDetailsManager(DataSource dataSource) {
		return new JdbcUserDetailsManager(dataSource);
	}

	// 앱이 시작되면 일반 사용자 hong 과 관리자 admin 을 만든다. 이미 있으면 건너뛴다.
	// roles("USER") 는 권한 ROLE_USER 를 저장한다. 비밀번호는 실습용 값이다.
	@Bean
	ApplicationRunner createUsers(JdbcUserDetailsManager users, PasswordEncoder encoder) {
		return (args) -> {
			if (!users.userExists("hong")) {
				users.createUser(User.withUsername("hong")
					.password(encoder.encode("hong1234"))
					.roles("USER")
					.build());
			}
			if (!users.userExists("admin")) {
				users.createUser(User.withUsername("admin")
					.password(encoder.encode("admin1234"))
					.roles("ADMIN")
					.build());
			}
		};
	}
}
