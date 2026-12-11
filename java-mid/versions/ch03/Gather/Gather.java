// 중급 3편: 스트림 Gatherer (Java 24 정식, LTS 기준 Java 25). Java 21에는 프리뷰로도 없다.
import java.util.List;
import java.util.Objects;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;

public class Gather {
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
        List<Integer> nums = List.of(1, 2, 3, 4, 5, 6, 7);
        System.out.println(nums.stream().gather(Gatherers.windowFixed(3)).toList());

        List<String> logs = List.of("OK", "OK", "FAIL", "FAIL", "FAIL", "OK");
        System.out.println(logs.stream().gather(dedupConsecutive()).toList());
        System.out.println(logs.stream().distinct().toList());
    }
}
