// 처리 결과와 값을 함께 돌려주는 제네릭 클래스. T 는 값의 타입이다.
public final class Result<T> {

    private final boolean ok;
    private final String code;
    private final T value;

    private Result(boolean ok, String code, T value) {
        this.ok = ok;
        this.code = code;
        this.value = value;
    }

    public static <T> Result<T> success(T value) {
        return new Result<>(true, "0000", value);
    }

    public static <T> Result<T> failure(String code) {
        return new Result<>(false, code, null);
    }

    public boolean isOk() { return ok; }
    public String getCode() { return code; }
    public T getValue() { return value; }

    @Override
    public String toString() {
        return ok ? "성공(" + value + ")" : "실패(" + code + ")";
    }
}
