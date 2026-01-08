package com.SpringBoost.cafe_house.Service;

import com.SpringBoost.cafe_house.Model.MenuBean;
import java.util.List;

public interface MenuService {
    List<MenuBean> getAllMenus();
    MenuBean getMenuById(int id);
    MenuBean saveMenu(MenuBean menu);
    void deleteMenu(int id);
    boolean isMenuNameUnique(String name);
    boolean isMenuNameUnique(String name, int id);
    List<MenuBean> getDeletedMenus();
    int restoreMenu(int id);
}