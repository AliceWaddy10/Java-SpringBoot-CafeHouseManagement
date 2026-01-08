package com.SpringBoost.cafe_house.Model;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MenuBean {

    private int id;
    private String name;
    private String photo;
    private double price;
    private int stock_qty;
    private boolean is_delete;
    private Integer category;
    private MultipartFile photos;
}