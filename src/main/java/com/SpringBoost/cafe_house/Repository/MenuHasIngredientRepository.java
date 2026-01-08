package com.SpringBoost.cafe_house.Repository;

import com.SpringBoost.cafe_house.Model.MenuHasIngredientBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MenuHasIngredientRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void save(MenuHasIngredientBean menuIngredient) {
        String sql = "INSERT INTO menu_has_ingredient (menu_id, ingredient_id) VALUES (?, ?)";
        jdbcTemplate.update(sql, menuIngredient.getMenuId(), menuIngredient.getIngredientId());
    }

    public List<MenuHasIngredientBean> findByMenuId(Integer menuId) {
        String sql = "SELECT * FROM menu_has_ingredient WHERE menu_id = ?";
        return jdbcTemplate.query(sql, 
            (rs, rowNum) -> {
                MenuHasIngredientBean mhi = new MenuHasIngredientBean();
                mhi.setMenuId(rs.getInt("menu_id"));
                mhi.setIngredientId(rs.getInt("ingredient_id"));
                return mhi;
            }, menuId);
    }

    public void deleteByMenuId(Integer menuId) {
        String sql = "DELETE FROM menu_has_ingredient WHERE menu_id = ?";
        jdbcTemplate.update(sql, menuId);
    }

    public List<MenuHasIngredientBean> findIngredientsWithNamesByMenuId(Integer menuId) {
        String sql = """
            SELECT mhi.menu_id, mhi.ingredient_id, i.name as ingredient_name, i.stock_qty 
            FROM menu_has_ingredient mhi 
            JOIN ingredient i ON mhi.ingredient_id = i.id 
            WHERE mhi.menu_id = ?
            """;
        return jdbcTemplate.query(sql, 
            (rs, rowNum) -> {
                MenuHasIngredientBean mhi = new MenuHasIngredientBean();
                mhi.setMenuId(rs.getInt("menu_id"));
                mhi.setIngredientId(rs.getInt("ingredient_id"));
                mhi.setIngredientName(rs.getString("ingredient_name"));
                mhi.setStockQty(rs.getInt("stock_qty"));
                return mhi;
            }, menuId);
    }
}