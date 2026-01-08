package com.SpringBoost.cafe_house.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetailBean {
	private Integer order; // This maps to the 'order' column (reserved keyword)
	private Integer menu;
	private int quantity;
	private String status;
	private double price;
}