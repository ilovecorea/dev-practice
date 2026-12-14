package com.example.trouble;

import org.springframework.http.HttpMethod;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// 가격 서버(price-server)를 HTTP로 호출한다. 두 클라이언트는 같은 요청을 다른 방식으로 보낸다.
@Component
public class RemotePriceClient {
    private static final String BASE_URL = "http://price-server:9090";
    private final RestClient defaultClient;
    private final RestClient simpleClient;

    public RemotePriceClient(RestClient.Builder builder) {
        this.defaultClient = builder.clone().baseUrl(BASE_URL).build();
        this.simpleClient = builder.clone().baseUrl(BASE_URL)
                .requestFactory(new SimpleClientHttpRequestFactory()).build();
    }

    public String fetch(long id, String client) {
        return fetch(id, client, "GET");
    }

    // 9편: method에 POST를 넘기면 같은 요청을 POST로 보낸다. 재시도 동작이 메서드에 따라 다른지 확인할 때 쓴다.
    public String fetch(long id, String client, String method) {
        RestClient rc = "simple".equals(client) ? simpleClient : defaultClient;
        return rc.method(HttpMethod.valueOf(method)).uri("/price?id={id}", id).retrieve().body(String.class);
    }
}
