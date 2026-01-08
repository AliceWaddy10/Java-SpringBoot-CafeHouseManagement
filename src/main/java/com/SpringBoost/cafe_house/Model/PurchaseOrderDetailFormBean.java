package com.SpringBoost.cafe_house.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderDetailFormBean {

    private Integer ingredientId;
    private Integer quantity;
    private Integer unitId;
    private Integer unitPrice;
    
    // Calculated line total
    public Integer getLineTotal() {
        if (quantity != null && unitPrice != null) {
            return quantity * unitPrice;
        }
        return 0;
    }
}
