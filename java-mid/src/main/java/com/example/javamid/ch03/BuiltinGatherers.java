package com.example.javamid.ch03;

import java.util.List;
import java.util.stream.Gatherers;

/**
 * 중급 3편 "내장 Gatherer" 절. 스트림 Gatherer는 Java 24에서 정식 도입되어(JEP 485), LTS 버전 기준으로 Java 25부터 쓸 수 있다.
 * java.util.stream.Gatherers 의 다섯 가지 가운데 mapConcurrent 를 뺀 네 가지를 쓴다.
 *  - windowFixed(3): 세 개씩 겹치지 않게 묶는다. 마지막에 남은 7은 [7] 로 묶인다.
 *  - windowSliding(3): 한 칸씩 옮기며 세 개씩 묶는다.
 *  - scan: 누적 합계처럼 중간 결과를 원소마다 내보낸다.
 *  - fold: 마지막 결과 하나만 내보낸다.
 * Java 21에서는 컴파일되지 않는다(versions/ch03/Gather).
 */
public class BuiltinGatherers {
    public static void main(String[] args) {
        List<Integer> nums = List.of(1, 2, 3, 4, 5, 6, 7);
        System.out.println(nums.stream().gather(Gatherers.windowFixed(3)).toList());
        System.out.println(nums.stream().gather(Gatherers.windowSliding(3)).toList());
        System.out.println(nums.stream().gather(Gatherers.scan(() -> 0, Integer::sum)).toList());
        System.out.println(nums.stream().gather(Gatherers.fold(() -> 0, Integer::sum)).toList());
    }
}
