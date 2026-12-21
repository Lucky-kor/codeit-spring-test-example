package com.codeit.codeitspringtestexample.member;

import com.codeit.codeitspringtestexample.member.dto.MemberPostDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class MemberAllIntegrationTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("회원 가입에 성공 후 해당 회원 정보를 삭제할 수 있다.") // E2E
    public void memberPostAndDeleteTest() throws Exception {
        // given
            // 1. 요청 json 데이터 필요
        MemberPostDto postDto = new MemberPostDto(
                "김러키",
                "lucky@cat.cat",
                "010-1234-1234"
        );

        String content = objectMapper.writeValueAsString(postDto);
        // when
        ResultActions actions = mvc.perform(
                post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(content)
        );
        // then
        actions
                // 상태코드가 201인지 검증
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", is(startsWith("/members/"))));

        // 이제 삭제 기능을 테스트해야 합니다.
        // 삭제를 위한 준비(given)은 이 전까지 실행한 모든 코드
        // given
        String location = actions
                .andReturn()
                .getResponse()
                .getHeader("Location");
        // when, then
        mvc.perform(
                delete(location) // location -> "/members/1234" 이렇게 붙어 오는 상태
                        .accept(MediaType.APPLICATION_JSON)

        ).andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("회원 가입에 성공 후 회원 삭제를 두 번 호출하면 예외 응답을 받을 수 있어야 합니다.") // E2E
    public void memberPostAndDeleteAndDeleteTest() throws Exception {
        // given
        // 1. 요청 json 데이터 필요
        MemberPostDto postDto = new MemberPostDto(
                "김러키",
                "lucky@cat.cat",
                "010-1234-1234"
        );

        String content = objectMapper.writeValueAsString(postDto);
        // when
        ResultActions actions = mvc.perform(
                post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(content)
        );
        // then
        actions
                // 상태코드가 201인지 검증
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", is(startsWith("/members/"))));

        // 이제 삭제 기능을 테스트해야 합니다.
        // 삭제를 위한 준비(given)은 이 전까지 실행한 모든 코드
        // given
        String location = actions
                .andReturn()
                .getResponse()
                .getHeader("Location");
        // when, then
        mvc.perform(
                delete(location) // location -> "/members/1234" 이렇게 붙어 오는 상태
                        .accept(MediaType.APPLICATION_JSON)

        ).andExpect(status().isNoContent());

        // when, then
        mvc.perform(
                delete(location) // location -> "/members/1234" 이렇게 붙어 오는 상태
                        .accept(MediaType.APPLICATION_JSON)
                ).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Member Not Found")))
                .andExpect(jsonPath("$.status", is(404)));
    }
}
