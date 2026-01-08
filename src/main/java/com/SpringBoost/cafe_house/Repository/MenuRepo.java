package com.SpringBoost.cafe_house.Repository;

import java.sql.PreparedStatement;
import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.SpringBoost.cafe_house.Model.CategoryBean;
import com.SpringBoost.cafe_house.Model.MenuBean;

@Repository
public class MenuRepo {
    private final JdbcTemplate jdbcTemplate;
    
    public MenuRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    // Add this method to check if a menu item has sufficient ingredients
    public boolean isMenuInStock(Integer menuId) {
        if (menuId == null) return false;
        
        String sql = """
            SELECT 
                CASE 
                    WHEN COUNT(mhi.ingredient_id) = 0 THEN TRUE  -- Menu has no ingredients, always in stock
                    WHEN MIN(i.stock_qty) >= 1 THEN TRUE         -- All ingredients have at least 1 unit
                    ELSE FALSE                                   -- At least one ingredient is out of stock
                END as in_stock
            FROM menu m
            LEFT JOIN menu_has_ingredient mhi ON m.id = mhi.menu_id
            LEFT JOIN ingredient i ON mhi.ingredient_id = i.id
            WHERE m.id = ? AND m.is_delete = false
            GROUP BY m.id
        """;
        
        try {
            Boolean result = jdbcTemplate.queryForObject(sql, Boolean.class, menuId);
            return result != null && result;
        } catch (Exception e) {
            return false;
        }
    }
    
    // Update getAllMenus to include stock status and sort by stock (in-stock first)
    public List<MenuBean> getAllMenus() {
        String sql = """
            SELECT m.*, 
                   CASE 
                       WHEN COUNT(mhi.ingredient_id) = 0 THEN TRUE
                       WHEN MIN(i.stock_qty) >= 1 THEN TRUE
                       ELSE FALSE
                   END as in_stock
            FROM menu m
            LEFT JOIN menu_has_ingredient mhi ON m.id = mhi.menu_id
            LEFT JOIN ingredient i ON mhi.ingredient_id = i.id
            WHERE m.is_delete = false
            GROUP BY m.id, m.name, m.photo, m.price, m.stock_qty, m.is_delete, m.category
            ORDER BY in_stock DESC, m.name ASC
        """;
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            MenuBean menu = new MenuBean();
            menu.setId(rs.getInt("id"));
            menu.setName(rs.getString("name"));
            menu.setPhoto(rs.getString("photo"));
            menu.setPrice(rs.getDouble("price"));
            menu.setStock_qty(rs.getInt("stock_qty"));
            menu.set_delete(rs.getBoolean("is_delete"));
            menu.setCategory(rs.getInt("category"));
            return menu;
        });
    }
    
    // Update findByCategoryId to include stock status and sort by stock (in-stock first)
    public List<MenuBean> findByCategoryId(int categoryId) {
        String sql = """
            SELECT m.*, 
                   CASE 
                       WHEN COUNT(mhi.ingredient_id) = 0 THEN TRUE
                       WHEN MIN(i.stock_qty) >= 1 THEN TRUE
                       ELSE FALSE
                   END as in_stock
            FROM menu m
            LEFT JOIN menu_has_ingredient mhi ON m.id = mhi.menu_id
            LEFT JOIN ingredient i ON mhi.ingredient_id = i.id
            WHERE m.category = ? AND m.is_delete = false
            GROUP BY m.id, m.name, m.photo, m.price, m.stock_qty, m.is_delete, m.category
            ORDER BY in_stock DESC, m.name ASC
        """;
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            MenuBean menu = new MenuBean();
            menu.setId(rs.getInt("id"));
            menu.setName(rs.getString("name"));
            menu.setPhoto(rs.getString("photo"));
            menu.setPrice(rs.getDouble("price"));
            menu.setStock_qty(rs.getInt("stock_qty"));
            menu.set_delete(rs.getBoolean("is_delete"));
            menu.setCategory(rs.getInt("category"));
            return menu;
        }, categoryId);
    }

    // Rest of your existing methods remain the same...
    public List<MenuBean> findAllMenus() {
        String sql = "SELECT * FROM menu";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(MenuBean.class));
    }

    public List<MenuBean> getMenusByCategory(int categoryId) {
        String sql = "SELECT * FROM menu WHERE category = ? AND is_delete = false";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(MenuBean.class), categoryId);
    }
    
    public Integer saveMenu(MenuBean menu) {
        String sql = "INSERT INTO menu (name, photo, price, stock_qty, is_delete, category) VALUES (?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, menu.getName());
            ps.setString(2, menu.getPhoto());
            ps.setDouble(3, menu.getPrice());
            ps.setInt(4, menu.getStock_qty());
            ps.setBoolean(5, menu.is_delete());
            ps.setObject(6, menu.getCategory());
            return ps;
        }, keyHolder);
        
        return keyHolder.getKey().intValue();
    }

    public MenuBean getById(Integer id) {
        String sql = "SELECT * FROM menu WHERE id = ? AND is_delete = false";
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(MenuBean.class), id);
        } catch (Exception e) {
            return null;
        }
    }

    public int updateMenu(MenuBean menu) {
        String sql = "UPDATE menu SET name = ?, photo = ?, price = ?, stock_qty = ?, category = ? WHERE id = ?";
        return jdbcTemplate.update(sql, menu.getName(), menu.getPhoto(), menu.getPrice(), 
                                  menu.getStock_qty(), menu.getCategory(), menu.getId());
    }

    public int deleteMenu(Integer id) {
        String sql = "UPDATE menu SET is_delete = true WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public List<CategoryBean> getAllCategories() {
        String sql = "SELECT * FROM category WHERE is_delete = false ORDER BY name";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CategoryBean.class));
    }
    
    public String getCategoryName(Integer categoryId) {
        if (categoryId == null) return "No category";
        
        try {
            String sql = "SELECT name FROM category WHERE id = ? AND is_delete = false";
            return jdbcTemplate.queryForObject(sql, String.class, categoryId);
        } catch (Exception e) {
            return "Unknown Category";
        }
    }
  
    public List<MenuBean> getDeletedMenus() {
        String sql = "SELECT * FROM menu WHERE is_delete = true";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(MenuBean.class));
    }

    public int restoreMenu(Integer id) {
        String sql = "UPDATE menu SET is_delete = false WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    } 

    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM menu WHERE name = ? AND is_delete = false";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name);
        return count != null && count > 0;
    }

    public boolean existsByNameAndIdNot(String name, int id) {
        String sql = "SELECT COUNT(*) FROM menu WHERE name = ? AND id != ? AND is_delete = false";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name, id);
        return count != null && count > 0;
    }
}