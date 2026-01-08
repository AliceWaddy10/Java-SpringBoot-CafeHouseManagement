package com.SpringBoost.cafe_house.Repository;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.SpringBoost.cafe_house.Model.IngredientBean;

@Repository
public class IngredientRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public int saveIngredient(IngredientBean obj) {
        String sql = "INSERT INTO ingredient(name, stock_qty, is_delete) VALUES (?, ?, 0)";
        Integer qty = obj.getStockQty() == null ? 0 : obj.getStockQty();
        return jdbcTemplate.update(sql, obj.getName(), qty);
    }

    /** Active list only */
    public List<IngredientBean> getList() {
        String sql = """
            SELECT id, name, stock_qty AS stockQty, is_delete AS deleted
            FROM ingredient
            WHERE is_delete = 0
            ORDER BY name
        """;
        return jdbcTemplate.query(sql,
            new org.springframework.jdbc.core.BeanPropertyRowMapper<>(IngredientBean.class));
    }

    /** Case-insensitive contains search on active only */
    public List<IngredientBean> getListByNameContainsIgnoreCase(String term) {
        String sql = """
            SELECT id, name, stock_qty AS stockQty, is_delete AS deleted
            FROM ingredient
            WHERE is_delete = 0 AND LOWER(name) LIKE ?
            ORDER BY name
        """;
        String pattern = "%" + (term == null ? "" : term.toLowerCase()) + "%";
        return jdbcTemplate.query(sql,
            new org.springframework.jdbc.core.BeanPropertyRowMapper<>(IngredientBean.class),
            pattern);
    }

    /** Read one active ingredient (for edit) */
    public IngredientBean getById(Integer ingId) {
        String sql = """
            SELECT id, name, stock_qty AS stockQty, is_delete AS deleted
            FROM ingredient
            WHERE id = ? AND is_delete = 0
        """;
        return jdbcTemplate.query(sql,
            new org.springframework.jdbc.core.BeanPropertyRowMapper<>(IngredientBean.class),
            ingId).stream().findFirst().orElse(null);
    }

    public int updateIngredient(IngredientBean obj) {
        String sql = "UPDATE ingredient SET name=?, stock_qty=? WHERE id=? AND is_delete = 0";
        Integer qty = obj.getStockQty() == null ? 0 : obj.getStockQty();
        return jdbcTemplate.update(sql, obj.getName(), qty, obj.getId());
    }

    /** SOFT delete */
    public int deleteIng(Integer ingId) {
        String sql = "UPDATE ingredient SET is_delete = 1 WHERE id = ? AND is_delete = 0";
        return jdbcTemplate.update(sql, ingId);
    }

    /** Restore a soft-deleted ingredient */
    public int restore(Integer ingId) {
        String sql = "UPDATE ingredient SET is_delete = 0 WHERE id = ? AND is_delete = 1";
        return jdbcTemplate.update(sql, ingId);
    }

    /** List of deleted ingredients (for “Recently Deleted”) */
    public List<IngredientBean> findDeleted() {
        String sql = """
            SELECT id, name, stock_qty AS stockQty, is_delete AS deleted
            FROM ingredient
            WHERE is_delete = 1
            ORDER BY name
        """;
        return jdbcTemplate.query(sql,
            new org.springframework.jdbc.core.BeanPropertyRowMapper<>(IngredientBean.class));
    }

    // Stock helpers (they operate regardless of delete state; keep or guard as you wish)
    public int addStockQuantity(Integer ingredientId, Integer quantityToAdd) {
        String sql = "UPDATE ingredient SET stock_qty = stock_qty + ? WHERE id = ? AND is_delete = 0";
        return jdbcTemplate.update(sql, quantityToAdd, ingredientId);
    }

    public int subtractStockQuantity(Integer ingredientId, Integer quantityToSubtract) {
        String sql = "UPDATE ingredient SET stock_qty = GREATEST(0, stock_qty - ?) WHERE id = ? AND is_delete = 0";
        return jdbcTemplate.update(sql, quantityToSubtract, ingredientId);
    }

    public Integer getCurrentStockQuantity(Integer ingredientId) {
        String sql = "SELECT COALESCE(stock_qty, 0) FROM ingredient WHERE id = ? AND is_delete = 0";
        return jdbcTemplate.queryForObject(sql, Integer.class, ingredientId);
    }

    // Dropdowns should ignore deleted
    public List<Map<String, Object>> findAll() {
        String sql = "SELECT id, name FROM ingredient WHERE is_delete = 0 ORDER BY name";
        return jdbcTemplate.queryForList(sql);
    }

    public List<Map<String, Object>> findAllWithStock() {
        String sql = "SELECT id, name, stock_qty FROM ingredient WHERE is_delete = 0 ORDER BY name";
        return jdbcTemplate.queryForList(sql);
    }

    public int countOutOfStock() {
        String sql = "SELECT COUNT(*) FROM ingredient WHERE is_delete = 0 AND stock_qty = 0";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
 // Check if ingredient has sufficient stock (ignores soft-deleted)
    public boolean hasSufficientStock(Integer ingredientId, Integer requiredQuantity) {
        Integer current = getCurrentStockQuantity(ingredientId); // already filters is_delete = 0
        return current != null && current >= (requiredQuantity == null ? 0 : requiredQuantity);
    }

}
