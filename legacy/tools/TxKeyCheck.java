import com.example.fw.CryptoUtil;
import java.io.BufferedReader;
import java.io.InputStreamReader;

/** 표준 입력의 "계좌번호 거래일자 거래시각 거래일련번호 거래고유키" 줄마다 고유키를 다시 만들어 비교한다. */
public class TxKeyCheck {
    public static void main(String[] args) throws Exception {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            String[] f = line.trim().split("\\s+");
            if (f.length != 5) continue;
            String key = CryptoUtil.txKey(f[0] + f[1] + f[2] + f[3]);
            System.out.println(f[3] + "\t" + (key.equals(f[4]) ? "SAME" : "DIFF") + "\t" + key);
        }
    }
}
