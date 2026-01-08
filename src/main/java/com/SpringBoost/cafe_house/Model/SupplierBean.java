package com.SpringBoost.cafe_house.Model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierBean {

    private Integer id;
    private String name;
    private String address;
    private String phone;
    private String email;
}
