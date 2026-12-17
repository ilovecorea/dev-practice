// 예외를 삼키는 코드 두 가지(빈 catch, finally 의 return)와 전달하는 고친 코드
public class SwallowDemo {

    static long balance = 10000;

    static void withdraw(long amount) {
        if (amount > balance) {
            throw new BizException("E101",
                    "잔액 부족: 잔액 " + balance + ", 요청 " + amount);
        }
        balance -= amount;
    }

    static boolean emptyCatch(long amount) {
        try {
            withdraw(amount);
        } catch (BizException e) {
            // 무시한다
        }
        return true;
    }

    static boolean returnInFinally(long amount) {
        try {
            withdraw(amount);
            return true;
        } finally {
            return true;              // try 에서 발생한 예외가 사라진다
        }
    }

    // 고친 코드: 처리할 수 없는 예외는 잡지 않고 호출한 쪽에 전달한다.
    static boolean propagate(long amount) {
        withdraw(amount);
        return true;
    }

    public static void main(String[] args) {
        System.out.println("빈 catch 결과 = " + emptyCatch(50000)
                + ", 잔액 = " + balance);
        System.out.println("finally return 결과 = " + returnInFinally(50000)
                + ", 잔액 = " + balance);
        try {
            propagate(50000);
        } catch (BizException e) {
            System.out.println("고친 코드: " + e.getCode() + " " + e.getMessage());
        }
    }
}
