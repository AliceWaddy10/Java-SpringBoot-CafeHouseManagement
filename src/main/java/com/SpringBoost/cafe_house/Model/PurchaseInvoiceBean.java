package com.SpringBoost.cafe_house.Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseInvoiceBean {

    private Integer id;
    private String invoiceNo; 
    private LocalDateTime date;
    private BigDecimal totalAmount;
   
}
