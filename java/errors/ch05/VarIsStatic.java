// 5편 「var로 지역 변수 타입 추론하기」
// var 는 동적 타입이 아니다. 컴파일할 때 x 가 int 로 정해지므로 2.5 를 넣을 수 없다.
public class VarIsStatic {
    public static void main(String[] args) {
        var x = 1;
        x = 2.5;
    }
}
