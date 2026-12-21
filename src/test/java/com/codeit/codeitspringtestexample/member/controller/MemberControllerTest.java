package com.codeit.codeitspringtestexample.member.controller;

import com.codeit.codeitspringtestexample.member.dto.MemberPatchDto;
import com.codeit.codeitspringtestexample.member.dto.MemberPostDto;
import com.codeit.codeitspringtestexample.member.dto.MemberResponseDto;
import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.mapper.MemberMapper;
import com.codeit.codeitspringtestexample.member.service.MemberService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
//import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = MemberController.class)
class MemberControllerTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MemberService memberService;

    @MockitoBean
    private MemberMapper memberMapper;

    @Test
    @DisplayName("/members POST 회원 가입 테스트")
    void postMemberTest() throws Exception {
        // given
        MemberPostDto dto = new MemberPostDto("김러키",
                "lucky@cat.cat",
                "010-1234-1234");

        String content = objectMapper.writeValueAsString(dto);
        Member responseMember = new Member();
        responseMember.setId(UUID.randomUUID());

        when(memberMapper.memberPostDtoToMember(
                any(MemberPostDto.class))).thenReturn(new Member());

        when(memberService.createMember(any(Member.class)))
                .thenReturn(responseMember);
        // when
        ResultActions actions = mvc.perform(
                post("/members")
                        .accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content)
        );
        // then
        actions
                // 상태코드가 201인지 검증
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", is(startsWith("/members/"))));
    }

    // 회원 단건 조회 테스트
    @Test
    @DisplayName("/members/{member-id} PATCH 성공 테스트")
    void patchMemberTest() throws Exception {
        // given
            // 1. 요청 dto, pathVariable, 응답 dto 준비
        String memberId = UUID.randomUUID().toString();
        MemberPatchDto requestDto = new MemberPatchDto(
                "김러키",
                "latte@cat.cat",
                "010-1111-2222"
        );
        MemberResponseDto responseDto = MemberResponseDto.builder()
                .id(UUID.fromString(memberId))
                .name("김러키")
                .email("latte@cat.cat")
                .phone("010-1111-2222")
                .build();
            // 2. 요청 객체 -> dto로 직렬화
        String requestContent = objectMapper.writeValueAsString(requestDto);
            // 3. 목 객체 행위 정의
        when(memberMapper.memberPatchDtoToMember(
                any(MemberPatchDto.class))).thenReturn(new Member());
        when(memberService.updateMember(any(Member.class)))
                        .thenReturn(new Member());
        when(memberMapper.memberToMemberResponseDto(any(Member.class)))
                .thenReturn(responseDto);
        // when
        ResultActions actions = mvc.perform(
                patch("/members/{member-id}", memberId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(requestContent)
        );
        // then
        actions.andExpect(status().isOk())
//                .andExpect(jsonPath("$.id", is(responseDto.getId())))
                .andExpect(jsonPath("$.name", is(responseDto.getName())))
                .andExpect(jsonPath("$.email", is(responseDto.getEmail())))
                .andExpect(jsonPath("$.phone", is(responseDto.getPhone())));
    }
}