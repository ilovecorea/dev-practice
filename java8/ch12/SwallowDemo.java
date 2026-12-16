// 예외를 삼키는 두 가지 코드: 빈 catch 와 finally 의 return.
public class SwallowDemo {

    static long balance = 10000;

    static void withdraw(long amount) {
        if (amount > balance) {
            throw new BizException("E101", "잔액 부족: 잔액 " + balance + ", 요청 " + amount);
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

    public static void main(String[] args) {
        System.out.println("빈 catch 결과 = " + emptyCatch(50000) + ", 잔액 = " + balance);
        System.out.println("finally return 결과 = " + returnInFinally(50000) + ", 잔액 = " + balance);
    }
}
