import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// List<Integer> 에서 값을 지우는 코드와 구분자 데이터를 나누는 코드의
// 나쁜 코드와 고친 코드
public class RemoveSplitDemo {

    public static void main(String[] args) {
        // 7. List<Integer> 에서 값 1 을 지운다
        List<Integer> seqs = new ArrayList<>(Arrays.asList(3, 2, 1));
        seqs.remove(1);                              // 1번 위치의 값을 지운다
        System.out.println("7. 나쁜 코드: " + seqs);
        seqs = new ArrayList<>(Arrays.asList(3, 2, 1));
        seqs.remove(Integer.valueOf(1));             // 값이 1인 요소를 지운다
        System.out.println("   고친 코드: " + seqs);

        // 8. 끝에 빈 항목이 있는 구분자 데이터를 나눈다
        String row = "110-001|김민수||";
        System.out.println("8. 나쁜 코드: " + row.split("\\|").length + "개 "
                + Arrays.toString(row.split("\\|")));
        System.out.println("   고친 코드: " + row.split("\\|", -1).length + "개 "
                + Arrays.toString(row.split("\\|", -1)));
    }
}
