package com.example.javamid.ch02;

import java.io.Serializable;
import java.util.Optional;

/**
 * 중급 2편 "값 기반 클래스" 절.
 * Optional 은 값 기반 클래스다. == 로 비교하거나 synchronized 의 잠금 객체로 쓰지 말아야 한다.
 * 비교는 equals 로 한다. Optional 은 Serializable 을 구현하지 않으므로 직렬화하는 클래스의 필드로 쓰면 직렬화가 실패한다.
 *
 * 아래 synchronized (a) 는 경고를 보려고 일부러 넣은 코드다. 그래서 이 프로젝트를 빌드하면 이 파일에서
 * "[identity] attempt to synchronize on an instance of a value-based class" 경고가 한 번 나온다.
 * 경고 문구는 errors/ch02/SyncOnOptional.java 로, 버전별 차이는 versions/ch02/Sync 로 확인한다.
 */
public class ValueBased {
    public static void main(String[] args) {
        Optional<String> a = Optional.of("Kim");
        Optional<String> b = Optional.of("Kim");
        System.out.println(a.equals(b));
        System.out.println(Serializable.class.isAssignableFrom(Optional.class));
        synchronized (a) {
            System.out.println("locked");
        }
    }
}
