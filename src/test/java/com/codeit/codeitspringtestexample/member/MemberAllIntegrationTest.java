package com.codeit.codeitspringtestexample.member;

import com.codeit.codeitspringtestexample.member.dto.MemberPatchDto;
import com.codeit.codeitspringtestexample.member.dto.MemberPostDto;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 수업의 E2E 시나리오를 MockMvc로 재현합니다. 요청부터 H2까지 실제 애플리케이션 코드를 거치며
 * 별도 서버나 네트워크는 사용하지 않습니다. 각 테스트가 끝나면 그 테스트의 변경을 롤백합니다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class MemberAllIntegrationTest {

    /** 전체 Spring 컨텍스트에서 실제 서비스와 매퍼가 연결된 컨트롤러를 호출합니다. */
    @Autowired
    private MockMvc mvc;

    /** 가입과 수정 요청을 JSON으로 직렬화합니다. */
    @Autowired
    private ObjectMapper objectMapper;

    /** 수정한 값을 1차 캐시 대신 H2에서 다시 읽도록 준비할 때만 사용합니다. */
    @Autowired
    private EntityManager entityManager;

    /**
     * 가입 응답의 주소를 다음 요청에 그대로 사용합니다.
     *
     * @throws Exception 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("가입한 회원의 주소로 삭제를 요청하면 204를 받는다")
    public void memberPostAndDeleteTest() throws Exception {
        // given - 각 테스트에서 독립적으로 회원을 만듭니다.
        String location = registerMember();

        // when + then - 삭제에 성공하면 응답 본문이 없습니다.
        mvc.perform(delete(location))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    /**
     * 동일한 요청도 첫 번째 실행이 회원 상태를 바꾸므로 두 번째 결과가 달라집니다.
     *
     * @throws Exception 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("가입한 회원을 두 번 삭제하면 첫 요청은 204, 다음 요청은 404가 된다")
    public void memberPostAndDeleteAndDeleteTest() throws Exception {
        // given - 가입과 첫 번째 삭제가 성공했는지 먼저 검증합니다.
        String location = registerMember();
        mvc.perform(delete(location)).andExpect(status().isNoContent());

        // when + then - 실제 서비스가 던진 예외를 전역 예외 처리기가 JSON으로 바꿉니다.
        mvc.perform(delete(location))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Member Not Found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    /**
     * 가입한 회원의 정보를 바꾼 후 같은 주소에서 새 값이 조회되는지 확인합니다.
     *
     * @throws Exception 요청 처리에 실패한 경우
     */
    @Test
    @DisplayName("가입 → 회원 정보 수정 → 같은 ID로 다시 조회하면 변경한 값이 보인다")
    void memberPostPatchAndGetTest() throws Exception {
        // given - Location에서 발급된 ID를 얻습니다. 요청마다 새 ID를 만들면 다른 회원이 됩니다.
        String location = registerMember();
        String memberId = location.substring("/members/".length());
        // 현재 수정 DTO는 세 값 모두 필수이며, 중복 검사를 통과하도록 새 연락처를 보냅니다.
        MemberPatchDto changes = new MemberPatchDto("김라떼", "latte@cat.cat", "010-2222-3333");

        // when - 수정 응답에서 대상 ID가 그대로인지 먼저 확인합니다.
        mvc.perform(patch(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changes)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(memberId))
                .andExpect(jsonPath("$.name").value("김라떼"));

        // 저장소 실습에서 배운 순서입니다. SQL을 실행하고 캐시를 비워도 커밋은 하지 않습니다.
        entityManager.flush();
        entityManager.clear();

        // then - 별도의 GET 요청으로 같은 회원의 세 값 모두 바뀌었는지 확인합니다.
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(memberId))
                .andExpect(jsonPath("$.name").value("김라떼"))
                .andExpect(jsonPath("$.email").value("latte@cat.cat"))
                .andExpect(jsonPath("$.phone").value("010-2222-3333"));
    }

    /**
     * 세 시나리오에서 반복되는 첫 단계입니다. 가입에 실패하면 이 단계에서 테스트가 멈춥니다.
     *
     * @return 새 회원의 주소. 예를 들어 {@code /members/발급된UUID} 형태입니다.
     * @throws Exception 가입 요청 처리에 실패한 경우
     */
    private String registerMember() throws Exception {
        MemberPostDto dto = new MemberPostDto("김러키", "lucky@cat.cat", "010-1234-1234");

        // 응답 본문이 비어 있으므로 Location 헤더에서 다음에 사용할 주소를 꺼냅니다.
        String location = mvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/members/")))
                .andReturn().getResponse().getHeader("Location");
        assertNotNull(location);
        return location;
    }
}
