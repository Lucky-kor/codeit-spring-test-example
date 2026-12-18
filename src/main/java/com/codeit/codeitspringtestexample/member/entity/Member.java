package com.codeit.codeitspringtestexample.member.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * 회원 테이블의 한 행에 대응하는 엔티티입니다.
 * 저장소 테스트에서는 실제로 저장하고, 서비스 단위 테스트에서는 메모리 안에서 사용합니다.
 * Lombok이 전체 필드 생성자와 빌더, 값을 읽고 바꾸는 메서드를 만들어 줍니다.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@Builder
public class Member {

    /** 새 회원을 저장할 때 JPA가 생성하는 식별자입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    /** 이름은 필수이며 동명이인을 허용합니다. */
    @Column(nullable = false)
    private String name;

    /** 이메일은 필수이며 서로 다른 두 회원이 같은 값을 가질 수 없습니다. */
    @Column(nullable = false, unique = true)
    private String email;

    /** 전화번호에도 이메일과 별개의 중복 방지 제약이 있습니다. */
    @Column(nullable = false, unique = true)
    private String phone;

    /** JPA가 조회한 데이터로 객체를 만들 때 사용할 기본 생성자입니다. */
    protected Member() {
    }
}
