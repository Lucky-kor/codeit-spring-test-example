package com.codeit.codeitspringtestexample.member.controller;

import com.codeit.codeitspringtestexample.exception.BusinessLogicException;
import com.codeit.codeitspringtestexample.exception.ExceptionCode;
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
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * MVC 슬라이스 테스트입니다. 요청 매핑, 검증, 예외 처리와 응답 변환을 실제로 실행합니다.
 * 서비스와 매퍼를 Mock으로 대체하므로 회원 데이터나 실행 중인 서버가 필요 없습니다.
 */
@WebMvcTest(controllers = MemberController.class)
class MemberControllerTest {

    /** 서버 포트를 열지 않고 Spring MVC에 요청을 전달합니다. */
    @Autowired
    private MockMvc mvc;

    /** 테스트에서 만든 DTO를 HTTP 요청에 담을 JSON 문자열로 바꿉니다. */
    @Autowired
    private ObjectMapper objectMapper;

    /** 저장 결과나 예외를 직접 지정할 수 있는 서비스 대역입니다. */
    @MockitoBean
    private MemberService memberService;

    /** DTO와 회원 객체 사이의 변환도 이번 테스트에서는 결과를 미리 정합니다. */
    @MockitoBean
    private MemberMapper memberMapper;

    /**
     * 본문 없이 201을 반환하는 가입 API에서는 새 회원의 주소를 확인합니다.
     *
     * @throws Exception MockMvc 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("POST 가입에 성공하면 Location에 저장된 회원의 ID가 들어간다")
    void postMemberTest() throws Exception {
        // given - 요청에는 ID가 없고, 서비스가 반환하는 회원에는 ID가 있습니다.
        MemberPostDto dto = new MemberPostDto("김러키", "lucky@cat.cat", "010-1234-1234");
        Member request = new Member();
        Member saved = Member.builder().id(UUID.randomUUID()).build();
        when(memberMapper.memberPostDtoToMember(any(MemberPostDto.class))).thenReturn(request);
        when(memberService.createMember(request)).thenReturn(saved);

        // when - contentType은 보내는 본문의 형식을 알려 줍니다.
        ResultActions actions = mvc.perform(post("/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        // then - 주소의 앞부분뿐 아니라 서비스가 돌려준 ID까지 일치해야 합니다.
        actions.andExpect(status().isCreated())
                .andExpect(header().string("Location", "/members/" + saved.getId()))
                .andExpect(content().string(""));
    }

    /**
     * 잘못된 이메일은 컨트롤러 본문에 들어가기 전에 검증에서 걸립니다.
     *
     * @throws Exception MockMvc 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("POST 이메일 형식이 잘못되면 400과 오류 필드를 반환한다")
    void postMemberInvalidEmail() throws Exception {
        // given - 다른 필드를 유효하게 두면 오류 목록의 유일한 항목이 email입니다.
        MemberPostDto dto = new MemberPostDto("김러키", "invalid", "010-1234-1234");

        // when + then - HTTP 상태와 응답 JSON의 status는 별도의 값이므로 각각 검증합니다.
        mvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("email"));

        verify(memberMapper, never()).memberPostDtoToMember(any());
        verify(memberService, never()).createMember(any());
    }

    /**
     * 입력 형식이 맞아도 서비스에서 중복 예외가 발생할 수 있습니다.
     *
     * @throws Exception MockMvc 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("POST 가입 정보가 중복되면 전역 예외 처리기가 409를 반환한다")
    void postMemberConflict() throws Exception {
        // given - 400 예제와 달리 매퍼와 서비스까지 실행됩니다.
        MemberPostDto dto = new MemberPostDto("김러키", "lucky@cat.cat", "010-1234-1234");
        Member request = new Member();
        when(memberMapper.memberPostDtoToMember(any(MemberPostDto.class))).thenReturn(request);
        when(memberService.createMember(request))
                .thenThrow(new BusinessLogicException(ExceptionCode.MEMBER_EXISTS));

        // when + then
        mvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Member Already Exists"));
    }

    /**
     * 경로의 ID와 본문의 수정 정보가 만나는 지점을 확인합니다.
     *
     * @throws Exception MockMvc 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("PATCH 경로의 ID를 회원에 넣고 수정 결과를 JSON으로 반환한다")
    void patchMemberTest() throws Exception {
        // given - 매퍼가 만든 객체에는 아직 ID가 없습니다.
        UUID id = UUID.randomUUID();
        MemberPatchDto dto = new MemberPatchDto("김러키", "latte@cat.cat", "010-1111-2222");
        Member request = new Member();
        Member updated = Member.builder().id(id).build();
        MemberResponseDto response = MemberResponseDto.builder()
                .id(id).name(dto.getName()).email(dto.getEmail()).phone(dto.getPhone()).build();
        when(memberMapper.memberPatchDtoToMember(any(MemberPatchDto.class))).thenReturn(request);
        when(memberService.updateMember(request)).thenReturn(updated);
        when(memberMapper.memberToMemberResponseDto(updated)).thenReturn(response);

        // when - 경로 변수는 patch에, 본문은 content에 따로 전달합니다.
        ResultActions actions = mvc.perform(patch("/members/{member-id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));

        // then - 미리 만든 응답만 검사하면 컨트롤러가 ID를 빠뜨려도 통과할 수 있습니다.
        assertEquals(id, request.getId());
        actions.andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value(dto.getName()))
                .andExpect(jsonPath("$.email").value(dto.getEmail()))
                .andExpect(jsonPath("$.phone").value(dto.getPhone()));
    }

    /**
     * 서비스의 회원을 응답 DTO로 변환해 돌려주는 경로입니다.
     *
     * @throws Exception MockMvc 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("GET 등록된 회원이면 200과 회원 정보를 반환한다")
    void getMemberTest() throws Exception {
        // given
        UUID id = UUID.randomUUID();
        Member found = Member.builder().id(id).name("김러키").build();
        when(memberService.findMember(id)).thenReturn(found);
        when(memberMapper.memberToMemberResponseDto(found))
                .thenReturn(MemberResponseDto.builder().id(id).name("김러키").build());

        // when + then - JSON에서 UUID는 문자열로 표현됩니다.
        mvc.perform(get("/members/{member-id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("김러키"));
    }

    /**
     * UUID 형식은 유효하지만 그 ID의 회원이 없는 경우입니다.
     *
     * @throws Exception MockMvc 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("GET 없는 회원이면 404를 반환하고 응답 DTO를 만들지 않는다")
    void getMemberNotFound() throws Exception {
        // given - 저장소를 직접 호출하지 않고 서비스가 던질 예외를 정합니다.
        UUID id = UUID.randomUUID();
        when(memberService.findMember(id))
                .thenThrow(new BusinessLogicException(ExceptionCode.MEMBER_NOT_FOUND));

        // when + then - 전역 예외 처리기가 예외를 어떤 응답으로 바꾸는지 확인합니다.
        mvc.perform(get("/members/{member-id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Member Not Found"));
        verify(memberService).findMember(id);
        verify(memberMapper, never()).memberToMemberResponseDto(any());
    }

    /**
     * 응답 본문이 없는 삭제 API는 HTTP 상태와 서비스에 전달된 ID를 확인합니다.
     *
     * @throws Exception MockMvc 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("DELETE 해당 ID의 삭제를 요청하고 본문 없이 204를 반환한다")
    void deleteMemberTest() throws Exception {
        // given - void 메서드는 Mock에서 별도 설정 없이 호출할 수 있습니다.
        UUID id = UUID.randomUUID();

        // when + then
        mvc.perform(delete("/members/{member-id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(memberService).deleteMember(id);
    }
}
