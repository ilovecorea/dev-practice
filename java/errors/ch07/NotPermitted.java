// 7편 「permits와 하위 타입의 수식어」
// permits 에서 Square 를 뺐으므로 Square 는 Shape 를 구현할 수 없다.
sealed interface Shape permits Circle {}

record Circle(double r) implements Shape {}

record Square(double side) implements Shape {}
