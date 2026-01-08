package com.SpringBoost.cafe_house.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CategoryBean {
    private int id;
    private String name;
    private boolean isDelete;  // Changed from is_delete to isDelete
}
