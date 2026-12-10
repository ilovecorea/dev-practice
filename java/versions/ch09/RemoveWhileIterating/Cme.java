import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Cme {
    public static void main(String[] args) {
        List<Integer> nums = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6));
        for (Integer n : nums) {
            if (n % 2 == 0) {
                nums.remove(n);
            }
        }
    }
}
