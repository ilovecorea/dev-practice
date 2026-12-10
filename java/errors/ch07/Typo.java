// 7편 「추상 클래스와 메서드 재정의」
// describe 를 descirbe 로 잘못 적었다. @Override 를 붙였으므로 컴파일러가 오류로 알려 준다.
abstract class TypoShape {
    String describe() { return "shape"; }
}

class TypoSquare extends TypoShape {
    @Override
    String descirbe() { return "square"; }
}
