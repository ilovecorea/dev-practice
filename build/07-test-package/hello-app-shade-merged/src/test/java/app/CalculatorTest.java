package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CalculatorTest {
    @Test
    void add() {
        assertEquals(3, Calculator.add(1, 2)); // 실패시켜 볼 때는 3 을 4 로 바꾼다(글의 11번째 줄)
    }

    @Test
    void divideByZero() {
        assertThrows(ArithmeticException.class, () -> Calculator.divide(1, 0));
    }
}

// Calculator 의 두 메서드를 확인하는 JUnit 테스트.
// add() 는 덧셈 결과를, divideByZero() 는 0 으로 나누면 ArithmeticException 이 발생하는지 확인한다.
// 주석을 클래스 뒤에 둔 것은 실패 출력(CalculatorTest.add:11)의 줄 번호를 글과 맞추기 위해서다.
