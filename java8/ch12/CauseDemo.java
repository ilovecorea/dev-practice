import java.io.IOException;

// 예외를 바꿔 던질 때 원래 예외를 cause 로 넘기지 않으면 원인이 사라진다.
public class CauseDemo {

    static String readRate(String productCode) throws IOException {
        throw new IOException("rate.dat 읽기 실패: 파일이 없습니다");
    }

    static String loseCause(String productCode) {
        try {
            return readRate(productCode);
        } catch (IOException e) {
            throw new BizException("E501", "금리 조회 실패");               // cause 를 넘기지 않았다
        }
    }

    static String keepCause(String productCode) {
        try {
            return readRate(productCode);
        } catch (IOException e) {
            throw new BizException("E501", "금리 조회 실패: " + productCode, e);
        }
    }

    public static void main(String[] args) {
        try {
            loseCause("DEP01");
        } catch (BizException e) {
            e.printStackTrace(System.out);
        }
        System.out.println("----");
        try {
            keepCause("DEP01");
        } catch (BizException e) {
            System.out.println("코드 = " + e.getCode());
            e.printStackTrace(System.out);
        }
    }
}
