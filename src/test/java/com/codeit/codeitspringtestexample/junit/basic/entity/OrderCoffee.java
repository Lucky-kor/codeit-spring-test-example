package com.codeit.codeitspringtestexample.junit.basic.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** 한 주문에 담긴 커피 한 종류를 나타냅니다. 같은 메뉴 여러 잔은 수량으로 표현합니다. */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class OrderCoffee {
    /** 커피의 종류를 구별하는 값입니다. */
    private UUID coffeeId;

    /** 이 메뉴를 주문한 잔 수입니다. 스탬프 계산에 쓰입니다. */
    private int quantity;

    /** 이 항목이 속한 주문입니다. */
    private Order order;

    /**
     * 이 항목의 주문을 지정하고 해당 주문의 목록에도 이 항목을 등록합니다.
     *
     * @param order 커피를 담을 주문
     */
    public void addOrder(Order order) {
        this.order = order;
        // 주문 쪽에서 먼저 추가한 경우에는 같은 항목을 두 번 넣지 않습니다.
        if (!order.getOrderCoffees().contains(this)) {
            order.addOrderCoffee(this);
        }
    }
}
