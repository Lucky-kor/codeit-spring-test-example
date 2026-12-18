package com.codeit.codeitspringtestexample.openapi.service;

import com.codeit.codeitspringtestexample.openapi.integration.PaymentGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {
    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private CheckoutService checkoutService;

    // 성공테스트
    @Test
    @DisplayName("유저의 아이디와 금액을 전달하면 인증 성공 후, 결제번호를 반환해야 합니다.")
    void authorize_then_capture_once_each() {
        // given
        String userId = "USER-001";
        long amount = 100_000;
        when(paymentGateway.authorize(anyString(), anyLong()))
                .thenReturn("SUC-001");
        doNothing().when(paymentGateway).capture(anyString());
        // when
        String authId = checkoutService.pay(userId, amount);
        // then
        assertEquals("SUC-001", authId);
    }
    // 실패테스트(2개 -> 음수 결제, 인증서버 실패)

    @Test
    @DisplayName("0 이하의 금액은 결제에 실패합니다.")
    void pay_then_less_zero_amount_test() {
        // given
        String userId = "USER-001";
        long amount = -100;
        // when, then
        assertThrows(IllegalArgumentException.class,
                () -> checkoutService.pay(userId, amount));
    }

    @Test
    @DisplayName("인증 서버에 문제가 있으면 결제에 실패해야 합니다.")
    void pay_failed_then_payment_gateway_exception() {
        // given
        String userId = "USER-001";
        long amount = 100_000;
        when(paymentGateway.authorize(anyString(), anyLong()))
                .thenThrow(new RuntimeException());
        // when, then
        assertThrows(NoSuchElementException.class,
                () -> checkoutService.pay(userId, amount));
    }
}