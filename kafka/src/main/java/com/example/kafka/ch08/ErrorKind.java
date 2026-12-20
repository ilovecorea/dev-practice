package com.example.kafka.ch08;

import org.apache.kafka.common.errors.ClusterAuthorizationException;
import org.apache.kafka.common.errors.GroupAuthorizationException;
import org.apache.kafka.common.errors.SaslAuthenticationException;
import org.apache.kafka.common.errors.SslAuthenticationException;
import org.apache.kafka.common.errors.TimeoutException;
import org.apache.kafka.common.errors.TopicAuthorizationException;

// 예외의 원인을 따라가며 어느 단계에서 실패했는지 정한다.
public final class ErrorKind {

    private ErrorKind() {
    }

    static String of(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t instanceof SslAuthenticationException) {
                return "TLS: 인증서와 truststore 를 확인";
            }
            if (t instanceof SaslAuthenticationException) {
                return "SASL: 사용자와 비밀번호를 확인";
            }
            if (t instanceof TopicAuthorizationException) {
                return "ACL: 토픽 권한을 확인";
            }
            if (t instanceof GroupAuthorizationException) {
                return "ACL: 그룹 권한을 확인";
            }
            // 멱등 생산자는 쓸 수 있는 토픽이 하나도 없으면 시작할 때 거부된다
            if (t instanceof ClusterAuthorizationException) {
                return "ACL: 이 사용자의 쓰기 권한을 모두 확인";
            }
            if (t instanceof TimeoutException) {
                return "접속: 주소, 포트, security.protocol 을 확인";
            }
        }
        return "그 밖의 오류";
    }
}
