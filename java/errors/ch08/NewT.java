// 8편 「런타임 타입 정보」
// 타입 소거 때문에 타입 매개변수로 객체를 만들 수 없다.
public class NewT<T> {
    T create() {
        return new T();
    }
}
