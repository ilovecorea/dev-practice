package com.example.deposit;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.deposit.common.ErrorCode;
import org.junit.jupiter.api.Test;

/** EXC-05: 오류 코드 형식. 코드 리뷰 지적 R-003에서 옮긴 검사다. */
class ErrorCodeTest {

    @Test
    void codesFollowFormat() {
        assertThat(ErrorCode.values())
                .as("EXC-05: 오류 코드는 업무약어-E일련번호(세 자리) 형식이다")
                .extracting(ErrorCode::code)
                .allMatch(code -> code.matches("(DEP|SYS)-E[0-9]{3}"))
                .doesNotHaveDuplicates();
    }
}
