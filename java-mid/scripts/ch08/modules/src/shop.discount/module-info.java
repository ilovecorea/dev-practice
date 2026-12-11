// 중급 8편 "module-info.java 작성" 절.
// shop.discount 모듈은 com.example.discount 패키지만 공개한다.
// com.example.discount.internal 패키지는 exports 에 없으므로 다른 모듈에서 쓸 수 없다.
module shop.discount {
    exports com.example.discount;
}
