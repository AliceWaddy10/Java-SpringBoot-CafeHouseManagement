package com.SpringBoost.cafe_house.Service;

import com.SpringBoost.cafe_house.Model.MenuBean;
import com.SpringBoost.cafe_house.Repository.MenuRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuServiceImpl implements MenuService {

    @Autowired
    private MenuRepo menuRepository;

    @Override
    public List<MenuBean> getAllMenus() {
        return menuRepository.getAllMenus();
    }

    @Override
    public MenuBean getMenuById(int id) {
        return menuRepository.getById(id);
    }

    @Override
    public MenuBean saveMenu(MenuBean menu) {
        if (menu.getId() == 0) {
            menu.set_delete(false);
        }
        // For existing implementation, you might need to adapt this
        Integer savedId = menuRepository.saveMenu(menu);
        if (savedId != null) {
            menu.setId(savedId);
        }
        return menu;
    }

    @Override
    public void deleteMenu(int id) {
        menuRepository.deleteMenu(id);
    }

    @Override
    public boolean isMenuNameUnique(String name) {
        // Allow duplicate names by always returning true
        return true;
    }

    @Override
    public boolean isMenuNameUnique(String name, int id) {
        // Allow duplicate names by always returning true
        return true;
    }

    @Override
    public List<MenuBean> getDeletedMenus() {
        return menuRepository.getDeletedMenus();
    }

    @Override
    public int restoreMenu(int id) {
        return menuRepository.restoreMenu(id);
    }
}