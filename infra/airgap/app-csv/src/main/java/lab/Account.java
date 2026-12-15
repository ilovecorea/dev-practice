package lab;

import com.fasterxml.jackson.databind.ObjectMapper;

/** 계좌 정보를 JSON 으로 바꾼다. 외부 라이브러리(Jackson)를 쓰는지 확인하는 용도다. */
public record Account(String number, long balance) {
    public String toJson() throws Exception {
        return new ObjectMapper().writeValueAsString(this);
    }
}
