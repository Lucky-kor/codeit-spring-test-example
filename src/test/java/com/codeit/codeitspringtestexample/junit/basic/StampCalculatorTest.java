package com.codeit.codeitspringtestexample.junit.basic;

import com.codeit.codeitspringtestexample.junit.basic.entity.Order;
import com.codeit.codeitspringtestexample.junit.basic.entity.OrderCoffee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** 같은 적립 규칙을 여러 상황에 적용합니다. 각 테스트는 필요한 데이터를 직접 준비합니다. */
public class StampCalculatorTest {

    /** 적립 후 총량을 구할 때 기존 보유량도 포함하는지 확인합니다. */
    @Test
    @DisplayName("3개를 보유하고 5개를 적립하면 총 8개가 된다")
    void calculateStampCountTest() {
        // given
        int nowCount = 3;
        int earned = 5;

        // when - static 메서드는 클래스 이름으로 바로 호출합니다.
        int actual = StampCalculator.calculateStampCount(nowCount, earned);

        // then
        assertEquals(8, actual);
    }

    /** 새 적립량이 없을 때 보유량이 사라지지 않는지 확인합니다. */
    @Test
    @DisplayName("추가 적립이 없으면 기존 3개가 유지된다")
    void noNewStamps() {
        // given
        int nowCount = 3;
        int earned = 0;

        // when
        int actual = StampCalculator.calculateStampCount(nowCount, earned);

        // then
        assertEquals(3, actual);
    }

    /** 커피가 하나도 없는 주문에서 합계의 시작값을 확인합니다. */
    @Test
    @DisplayName("빈 주문에는 스탬프가 적립되지 않는다")
    void emptyOrder() {
        // given - 새 주문에는 아직 커피가 없습니다.
        Order order = new Order();

        // when
        int actual = StampCalculator.calculateEarnedStampCount(order);

        // then
        assertEquals(0, actual);
    }

    /** 주문 항목이 하나여도 여러 잔을 살 수 있습니다. */
    @Test
    @DisplayName("한 종류를 4잔 주문하면 4개가 적립된다")
    void oneMenuWithMultipleCups() {
        // given - 수량을 설정한 뒤 주문 목록에 넣어야 계산에 포함됩니다.
        Order order = new Order();
        OrderCoffee coffee = new OrderCoffee();
        coffee.setQuantity(4);
        order.addOrderCoffee(coffee);

        // when
        int actual = StampCalculator.calculateEarnedStampCount(order);

        // then
        assertEquals(4, actual);
    }

    /** 서로 다른 메뉴의 수량이 모두 더해지는지 확인합니다. */
    @Test
    @DisplayName("두 종류를 각각 2잔과 3잔 주문하면 5개가 적립된다")
    void calculateEarnedStampCountByOrder() {
        // given - 서로 다른 커피에 식별자를 붙이고 같은 주문에 연결합니다.
        Order order = new Order();
        OrderCoffee first = new OrderCoffee();
        first.setCoffeeId(UUID.randomUUID());
        first.setQuantity(2);
        first.addOrder(order);

        OrderCoffee second = new OrderCoffee();
        second.setCoffeeId(UUID.randomUUID());
        second.setQuantity(3);
        second.addOrder(order);

        // when
        int actual = StampCalculator.calculateEarnedStampCount(order);

        // then - 메뉴는 두 종류이지만 적립 기준은 총 다섯 잔입니다.
        assertEquals(5, actual);
    }
}
