package com.SpringBoost.cafe_house.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MenuHasIngredientBean {
    private Integer menuId;
    private Integer ingredientId;
    
    // Additional fields for display (not in database)
    private String ingredientName;
    private Integer stockQty;
    private Integer quantity = 1; // Default quantity since your table doesn't have quantity column
}