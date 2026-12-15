package com.example.demo.config;

import com.example.demo.notification.EmailSender;
import com.example.demo.notification.SmsSender;
import org.springframework.beans.factory.BeanRegistrar;
import org.springframework.beans.factory.BeanRegistry;
import org.springframework.core.env.Environment;

// 3편 "BeanRegistrar"(Spring Framework 7.0): app.sender 값에 따라 등록할 구현 클래스를 고른다.
// 글의 실습에서는 EmailSender, SmsSender 의 @Component 를 빼고 AppConfig 에 @Import(SenderRegistrar.class) 를 붙였다.
// 이 프로젝트는 두 클래스를 컴포넌트 스캔으로도 등록하므로 AppConfig 에서 가져오지 않고,
// SenderRegistrarTest 가 이 클래스만 가져온 컨텍스트로 동작을 확인한다.
public class SenderRegistrar implements BeanRegistrar {

	@Override
	public void register(BeanRegistry registry, Environment env) {
		String type = env.getProperty("app.sender", "email");
		if (type.equals("sms")) {
			registry.registerBean("notificationSender", SmsSender.class);
		} else {
			registry.registerBean("notificationSender", EmailSender.class);
		}
	}
}
