package com.example.java.ch09;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.List;

/**
 * 9편 「순회 중 요소 삭제」
 * for-each 문으로 ArrayList 를 순회하면서 remove 를 호출하면 ConcurrentModificationException 이 발생할 수 있다.
 * 조건에 맞는 요소를 삭제할 때는 removeIf 를 쓴다.
 * 글의 코드는 예외로 프로그램이 끝나지만, 여기서는 예외를 잡아 출력한다.
 */
public class RemoveWhileIterating {

    public static void main(String[] args) {
        List<Integer> nums = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6));
        try {
            for (Integer n : nums) {
                if (n % 2 == 0) {
                    nums.remove(n);
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println(e);
        }

        // 권장하는 방법
        List<Integer> safe = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6));
        safe.removeIf(n -> n % 2 == 0);
        System.out.println(safe);
    }
}
