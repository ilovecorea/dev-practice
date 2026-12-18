package com.example.inner.mci;

import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * MCI 설정(application.yml 의 inner.mci).
 * channels: 받아 주는 채널 구분 코드
 * routes: 거래 코드 앞 세 글자와 보낼 시스템 이름
 * systems: 시스템 이름과 주소
 */
@ConfigurationProperties("inner.mci")
public record MciProperties(List<String> channels, Map<String, String> routes, Map<String, String> systems) {
}
