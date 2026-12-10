// 7편 「sealed 타입과 switch」
// case Square 를 지웠다. sealed 타입의 하위 타입을 빠뜨리면 컴파일러가 알려 준다.
sealed interface Shape permits Circle, Square {}

record Circle(double r) implements Shape {}

record Square(double side) implements Shape {}

class SwMissing {
    static double area(Shape s) {
        return switch (s) {
            case Circle c -> Math.PI * c.r() * c.r();
        };
    }
}
