// 5편 「확대 변환과 축소 변환」
// Narrowing.java 에서 리터럴 오류를 뺀 두 줄이다.
public class NarrowingTypes {
    public static void main(String[] args) {
        byte a = 10, b = 20;
        byte c = a + b;   // 오류: a + b의 결과는 int
        float f = 0.1;    // 오류: 0.1은 double 리터럴
    }
}
