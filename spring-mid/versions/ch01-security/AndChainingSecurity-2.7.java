// 2.7 이전에 쓰던 and() 연결 방식의 보안 설정 조각(원고 1편 "버전별 차이").
// 2.7 에서는 requestMatchers 대신 antMatchers 로 써야 컴파일된다. 3.5 는 경고, 4.2 는 컴파일 오류다.

http.authorizeRequests()
	.requestMatchers("/api/public/**").permitAll()
	.anyRequest().authenticated()
	.and()
	.httpBasic()
	.and()
	.csrf().disable();
