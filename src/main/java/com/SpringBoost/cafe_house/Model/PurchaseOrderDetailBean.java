package com.SpringBoost.cafe_house.Model;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseOrderDetailBean {

    private Integer id;
    private Integer ingredientId;         
    private Integer quantity;
    private BigDecimal unitPrice;
    private Integer supplierId;
    private Integer purchaseInvoiceId;
    
}
