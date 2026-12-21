package com.codeit.codeitspringtestexample.member.mapper;

import com.codeit.codeitspringtestexample.member.dto.MemberPatchDto;
import com.codeit.codeitspringtestexample.member.dto.MemberPostDto;
import com.codeit.codeitspringtestexample.member.dto.MemberResponseDto;
import com.codeit.codeitspringtestexample.member.entity.Member;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * DTO와 엔티티의 같은 이름을 가진 필드를 연결합니다.
 * MapStruct가 컴파일할 때 구현 클래스를 만들고 Spring이 이를 컨트롤러에 주입합니다.
 */
@Mapper(componentModel = "spring")
public interface MemberMapper {

    /**
     * 가입 요청의 이름, 이메일, 전화번호를 회원 객체에 옮깁니다.
     *
     * @param memberPostDto 컨트롤러가 받은 가입 정보
     * @return 저장 전의 회원
     */
    // ID는 JPA가 생성하므로 요청에서 복사할 대상에서 제외합니다.
    @Mapping(target = "id", ignore = true)
    Member memberPostDtoToMember(MemberPostDto memberPostDto);

    /**
     * 저장된 회원 정보를 응답 본문에 넣을 수 있는 형태로 변환합니다.
     *
     * @param member ID가 발급된 회원
     * @return ID와 회원 정보가 담긴 응답 DTO
     */
    MemberResponseDto memberToMemberResponseDto(Member member);

    /**
     * 수정할 이름과 연락처를 복사합니다. 경로의 ID는 컨트롤러에서 추가합니다.
     *
     * @param memberPatchDto 검증을 통과한 수정 요청
     * @return 아직 ID를 채우지 않은 회원 객체
     */
    @Mapping(target = "id", ignore = true)
    Member memberPatchDtoToMember(MemberPatchDto memberPatchDto);
}
