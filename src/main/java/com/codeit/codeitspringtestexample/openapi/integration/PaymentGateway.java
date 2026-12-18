package com.codeit.codeitspringtestexample.openapi.integration;

/**
 * 결제 서비스가 외부 결제사에 요청할 두 동작입니다.
 * 테스트에서는 직접 만든 Spy나 Mockito Mock으로 이 역할을 대신합니다.
 */
public interface PaymentGateway {

    /**
     * 결제할 사용자와 금액을 전달해 승인을 요청합니다.
     *
     * @param userId 결제할 사용자 ID
     * @param amount 승인받을 금액
     * @return 다음 결제 단계에서 사용할 승인 번호
     * @throws RuntimeException 승인 요청에 실패한 경우
     */
    String authorize(String userId, long amount);

    /**
     * 승인받은 결제를 확정합니다. 반환값이 없어 테스트에서 호출 기록을 확인합니다.
     *
     * @param authId 승인 단계에서 받은 번호
     */
    void capture(String authId);
}
