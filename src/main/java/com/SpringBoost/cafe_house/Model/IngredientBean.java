package com.SpringBoost.cafe_house.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor

public class IngredientBean {

	private Integer id;
	private String name;
	private Integer stockQty; 
	private boolean deleted;
}
