package com.SpringBoost.cafe_house.Model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor

public class PaymentBean {
	private Integer id;
    private Integer paymentMethod;
    private LocalDateTime date;
    private Integer order;
    private Double amount;
    private String paymentMethodName;
}
