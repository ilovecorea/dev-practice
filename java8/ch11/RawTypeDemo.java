import java.util.ArrayList;
import java.util.List;

// raw 타입으로 받은 목록에 다른 타입이 섞이면, 넣을 때가 아니라 꺼낼 때 예외가 발생한다.
public class RawTypeDemo {

    static void addLegacy(List list) {
        list.add(Integer.valueOf(1000));               // 오래된 코드가 raw 타입으로 값을 넣는다
    }

    public static void main(String[] args) {
        List<String> accountNos = new ArrayList<>();
        accountNos.add("110-001");
        addLegacy(accountNos);
        System.out.println("크기 = " + accountNos.size());
        for (String no : accountNos) {
            System.out.println(no.length());
        }
    }
}
