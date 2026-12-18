package com.codeit.codeitspringtestexample.member.mapper;

import com.codeit.codeitspringtestexample.member.dto.MemberPostDto;
import com.codeit.codeitspringtestexample.member.entity.Member;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MemberMapper {
    Member memberPostDtoToMember(MemberPostDto memberPostDto);
    MemberPostDto memberPostDtoToMemberPostDto(Member member);
}
