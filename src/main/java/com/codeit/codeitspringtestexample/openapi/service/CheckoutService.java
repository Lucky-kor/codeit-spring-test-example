package com.codeit.codeitspringtestexample.openapi.service;

import com.codeit.codeitspringtestexample.openapi.integration.PaymentGateway;
import lombok.AllArgsConstructor;

import java.util.NoSuchElementException;

/**
 * 금액 검사, 승인 요청, 결제 확정을 차례로 처리합니다.
 * 생성자에 테스트 대역을 전달하면 결제사에 접속하지 않고도 각 단계를 확인할 수 있습니다.
 */
@AllArgsConstructor
public class CheckoutService {

    /** 승인과 결제 확정을 요청할 대상입니다. */
    private final PaymentGateway paymentGateway;

    /**
     * 양수인 금액만 승인 요청하고, 받은 승인 번호로 결제를 확정합니다.
     *
     * @param userId 결제할 사용자 ID
     * @param amount 결제할 금액
     * @return 결제 확정에 사용한 승인 번호
     * @throws IllegalArgumentException 금액이 0 이하인 경우
     * @throws NoSuchElementException 승인 단계에서 외부 시스템이 런타임 예외를 던진 경우
     */
    public String pay(String userId, long amount) {
        // 잘못된 입력은 외부에 요청을 보내기 전에 거절합니다.
        if (amount <= 0) {
            throw new IllegalArgumentException("결제 금액은 0원보다 커야 합니다.");
        }

        String authId;
        try {
            authId = paymentGateway.authorize(userId, amount);
        } catch (RuntimeException e) {
            // 승인 실패를 서비스에서 사용하는 예외로 바꾸고, 원래 예외도 원인으로 남깁니다.
            throw new NoSuchElementException("EXT-001 payment auth failed", e);
        }

        // 승인이 성공한 경우에만 여기에 도달합니다.
        paymentGateway.capture(authId);
        return authId;
    }
}
