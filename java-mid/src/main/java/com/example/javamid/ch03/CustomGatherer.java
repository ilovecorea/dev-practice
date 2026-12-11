package com.example.javamid.ch03;

import java.util.List;
import java.util.Objects;
import java.util.stream.Gatherer;

/**
 * 중급 3편 "Gatherer 직접 만들기" 절.
 * Gatherer.ofSequential 에 상태를 만드는 함수와 원소를 처리하는 함수를 넘겨 새 중간 연산을 만든다.
 * distinct 는 스트림 전체에서 중복을 없애 마지막 OK 를 버리지만, dedupConsecutive 는 연속된 중복만 없앤다.
 */
public class CustomGatherer {
    /**
     * 바로 앞 원소와 같은 원소를 건너뛰는 Gatherer.
     * State 에는 마지막으로 내보낸 원소가 저장된다. 원소를 다음 단계로 보낼 때 downstream.push 를 호출하고,
     * 계속 받을 수 있으면 true 를 반환한다.
     */
    static <T> Gatherer<T, ?, T> dedupConsecutive() {
        class State { T last; boolean seen; }
        return Gatherer.ofSequential(
            State::new,
            (state, element, downstream) -> {
                if (state.seen && Objects.equals(state.last, element)) {
                    return true;
                }
                state.seen = true;
                state.last = element;
                return downstream.push(element);
            });
    }

    public static void main(String[] args) {
        List<String> logs = List.of("OK", "OK", "FAIL", "FAIL", "FAIL", "OK");
        System.out.println(logs.stream().gather(dedupConsecutive()).toList());
        System.out.println(logs.stream().distinct().toList());
    }
}
