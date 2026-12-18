package com.codeit.codeitspringtestexample.openapi.service;

import com.codeit.codeitspringtestexample.openapi.integration.SpyPaymentGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** 직접 작성한 Spy의 기록과 {@link CheckoutServiceTest}의 Mockito 검증을 비교합니다. */
class CheckoutSpyTest {

    /** 리스트에 남은 두 호출을 순서대로 읽어 승인 번호가 어떻게 전달됐는지 확인합니다. */
    @Test
    @DisplayName("직접 만든 Spy에 승인 요청과 결제 확정이 순서대로 기록된다")
    void record_payment_steps() {
        // given - Mockito 없이 생성자에 직접 대역을 넣습니다.
        SpyPaymentGateway gateway = new SpyPaymentGateway();
        CheckoutService service = new CheckoutService(gateway);

        // when
        service.pay("USER-001", 100_000);

        // then - List는 항목의 값과 순서가 모두 일치해야 같습니다.
        assertEquals(List.of("authorize: USER-001 : 100000", "capture: AUTH-123"), gateway.calls);
    }
}
