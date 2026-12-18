package com.codeit.codeitspringtestexample.member;

import com.codeit.codeitspringtestexample.member.dto.MemberPostDto;
import com.codeit.codeitspringtestexample.member.entity.Member;
import com.codeit.codeitspringtestexample.member.mapper.MemberMapper;
import com.codeit.codeitspringtestexample.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/members")
public class MemberController {
    private final MemberService memberService;
    private final MemberMapper memberMapper;

    @PostMapping
    public ResponseEntity postMember(@Valid @RequestBody MemberPostDto dto) {
        Member member = memberMapper.memberPostDtoToMember(dto);

    }

    public ResponseEntity patchMember() {}

    public ResponseEntity getMember() {

    }

    public ResponseEntity deleteMember() {

    }
}
