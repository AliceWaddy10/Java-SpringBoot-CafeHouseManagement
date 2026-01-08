package com.SpringBoost.cafe_house.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class TableBean {

	private int id;
	private String name;
	private boolean isdelete;
	private TableStatus status;
	
}