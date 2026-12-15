package egovframework.example.sample.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 4, 6, 7, 10편에서 curl 로 보낸 요청을 MockMvc 로 다시 보낸다.
 * MockMvc 요청의 기본 locale 은 영어이므로, 한국어 메시지를 확인하는 요청에는 locale 을 지정한다.
 *
 * (요약) 4, 6, 7, 10편에서 curl 로 보낸 요청을 MockMvc 로 다시 보낸다.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SampleWebTest {

	@Autowired
	MockMvc mvc;

	@Test
	void validationErrors() throws Exception {
		// 6편: 네 가지 규칙을 어긴 등록 요청은 저장되지 않고 등록 화면이 오류 목록과 함께 다시 나온다
		mvc.perform(post("/addSample.do").locale(Locale.KOREA)
				.param("name", "").param("description", "가".repeat(201))
				.param("useYn", "X").param("regUser", ""))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.allOf(
				org.hamcrest.Matchers.containsString("사용여부는 Y 또는 N 이어야 합니다."),
				org.hamcrest.Matchers.containsString("카테고리명은 필수 입력값입니다."),
				org.hamcrest.Matchers.containsString("등록자는 필수 입력값입니다."),
				org.hamcrest.Matchers.containsString("설명은 200자를 초과할 수 없습니다."))));
	}

	@Test
	void blankNameRejected() throws Exception {
		// 6편: @NotBlank 로 바꾼 뒤에는 공백만 입력한 이름도 오류가 된다(템플릿 그대로면 302 로 저장된다)
		mvc.perform(post("/addSample.do").locale(Locale.KOREA)
				.param("name", "   ").param("description", "공백 이름")
				.param("useYn", "Y").param("regUser", "tester"))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("카테고리명은 필수 입력값입니다.")));
	}

	@Test
	void noDataIs500() throws Exception {
		// 4, 7편: 없는 ID 로 수정 화면을 요청하면 업무 예외가 공통 오류 화면과 500 으로 끝난다
		mvc.perform(post("/updateSampleView.do").param("id", "SAMPLE-99999"))
			.andExpect(status().isInternalServerError());
	}

	@Test
	void sampleCount() throws Exception {
		// 10편: Service 를 거쳐 게시물 건수를 돌려준다
		mvc.perform(get("/sample/count.do"))
			.andExpect(status().isOk())
			.andExpect(content().string("114"));
	}
}
