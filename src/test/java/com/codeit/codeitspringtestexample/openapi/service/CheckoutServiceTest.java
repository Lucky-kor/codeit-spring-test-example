package com.codeit.codeitspringtestexample.openapi.service;

import com.codeit.codeitspringtestexample.openapi.integration.PaymentGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 실제 결제 없이 외부 시스템의 성공과 실패를 재현합니다.
 * Given의 스터빙과 Then의 호출 검증이 각각 무엇을 하는지 구분해 보세요.
 */
@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    /** 테스트마다 다른 동작을 지정할 수 있는 가짜 결제사입니다. */
    @Mock
    private PaymentGateway paymentGateway;

    /** Mock 결제사를 전달받아 실제 결제 순서를 실행합니다. */
    @InjectMocks
    private CheckoutService checkoutService;

    /** 반환되는 승인 번호와 결제 확정에 사용한 번호가 같은지 확인합니다. */
    @Test
    @DisplayName("승인에 성공하면 받은 번호로 한 번 결제를 확정한다")
    void authorize_then_capture_once_each() {
        // given - anyString과 anyLong은 여러 입력에 같은 응답을 주기 위한 인자 조건입니다.
        String userId = "USER-001";
        long amount = 100_000;
        when(paymentGateway.authorize(anyString(), anyLong())).thenReturn("SUC-001");
        // void 메서드는 기본적으로 아무 일도 하지 않습니다. 여기서는 수업 문법을 보여 줍니다.
        doNothing().when(paymentGateway).capture("SUC-001");

        // when
        String authId = checkoutService.pay(userId, amount);

        // then - 스터빙과 별개로 실제 인자와 호출 횟수를 확인합니다.
        assertEquals("SUC-001", authId);
        verify(paymentGateway, times(1)).authorize(userId, amount);
        verify(paymentGateway, times(1)).capture("SUC-001");
    }

    /** 첫 번째 인자를 읽어 사용자마다 다른 승인 번호가 나오도록 설정합니다. */
    @Test
    @DisplayName("사용자에 따라 달라지는 승인 번호를 각각 결제 확정에 사용한다")
    void capture_each_users_authorization() {
        // given - 지금은 동작을 등록합니다. 람다 안의 코드는 authorize 호출 시 실행됩니다.
        doAnswer(invocation -> {
            String userId = invocation.getArgument(0);
            return "AUTH-" + userId;
        }).when(paymentGateway).authorize(anyString(), anyLong());

        // when - 같은 설정으로 두 번 호출해 봅니다.
        checkoutService.pay("A", 1_000);
        checkoutService.pay("B", 2_000);

        // then - 서비스가 각 응답을 다음 단계에 제대로 전달했는지 확인합니다.
        verify(paymentGateway).capture("AUTH-A");
        verify(paymentGateway).capture("AUTH-B");
    }

    /** 음수 입력은 외부 승인 요청 전에 거절해야 합니다. */
    @Test
    @DisplayName("음수 금액으로는 결제사에 승인을 요청하지 않는다")
    void pay_then_less_zero_amount_test() {
        // given
        long amount = -100;

        // when
        assertThrows(IllegalArgumentException.class, () -> checkoutService.pay("USER-001", amount));

        // then - 호출될 일이 없으므로 별도의 스터빙도 필요 없습니다.
        verify(paymentGateway, never()).authorize(any(), anyLong());
        verify(paymentGateway, never()).capture(any());
    }

    /** 0을 따로 검사하면 서비스 조건에서 등호를 빠뜨리는 실수를 발견할 수 있습니다. */
    @Test
    @DisplayName("0원도 결제할 수 없다")
    void zero_is_rejected() {
        // given
        long amount = 0;

        // when
        assertThrows(IllegalArgumentException.class, () -> checkoutService.pay("USER-001", amount));

        // then
        verify(paymentGateway, never()).authorize(any(), anyLong());
        verify(paymentGateway, never()).capture(any());
    }

    /** 0 바로 다음 값으로 허용되는 최소 정수 금액을 확인합니다. */
    @Test
    @DisplayName("1원은 승인과 결제 확정을 진행한다")
    void one_is_allowed() {
        // given
        when(paymentGateway.authorize("USER-001", 1L)).thenReturn("AUTH-1");

        // when
        String authId = checkoutService.pay("USER-001", 1L);

        // then
        assertEquals("AUTH-1", authId);
        verify(paymentGateway).capture("AUTH-1");
    }

    /** 승인 실패 예외가 서비스에서 어떻게 바뀌는지 확인합니다. */
    @Test
    @DisplayName("승인 서버에서 오류가 발생하면 결제를 확정하지 않는다")
    void pay_failed_then_payment_gateway_exception() {
        // given - 결제사 응답을 직접 기다리지 않고 예외 상황을 재현합니다.
        when(paymentGateway.authorize("USER-001", 100_000L))
                .thenThrow(new RuntimeException("승인 서버 오류"));

        // when
        NoSuchElementException error = assertThrows(NoSuchElementException.class,
                () -> checkoutService.pay("USER-001", 100_000L));

        // then - 승인 요청은 있었지만 확정 요청은 없어야 합니다.
        assertEquals("EXT-001 payment auth failed", error.getMessage());
        verify(paymentGateway).authorize("USER-001", 100_000L);
        verify(paymentGateway, never()).capture(any());
    }
}
