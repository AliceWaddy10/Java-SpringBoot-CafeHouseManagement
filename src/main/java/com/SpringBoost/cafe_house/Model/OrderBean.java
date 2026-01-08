package com.SpringBoost.cafe_house.Model;

import java.sql.Timestamp; // FIX: correct package

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter @Getter
@AllArgsConstructor @NoArgsConstructor
public class OrderBean {
    private int id;
    private Timestamp order_time;
    private Integer table;
    private boolean takeaway; // Lombok => isTakeaway()/setTakeaway()
}
