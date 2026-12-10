// 5편 「확대 변환과 축소 변환」
// 범위가 좁은 타입으로 바꾸는 축소 변환은 캐스트를 적어야 한다. 아래 세 줄은 모두 컴파일 오류다.
public class Narrowing {
    public static void main(String[] args) {
        byte a = 10, b = 20;
        byte c = a + b;   // 오류: a + b의 결과는 int
        float f = 0.1;    // 오류: 0.1은 double 리터럴
        long big = 3_000_000_000;  // 오류: L을 붙이지 않은 리터럴은 int
    }
}
