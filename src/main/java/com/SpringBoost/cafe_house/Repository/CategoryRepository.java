package com.SpringBoost.cafe_house.Repository;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;


import com.SpringBoost.cafe_house.Model.CategoryBean;


import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class CategoryRepository {
	
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<CategoryBean> findAll() {
        String sql = "SELECT * FROM cafe_house.category WHERE is_delete = false ORDER BY id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CategoryBean.class));
    }

    public List<CategoryBean> findAllWithDeleted() {
        String sql = "SELECT * FROM cafe_house.category ORDER BY id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CategoryBean.class));
    }

    public CategoryBean findById(int id) {
        String sql = "SELECT * FROM cafe_house.category WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(CategoryBean.class), id);
        } catch (Exception e) {
            return null;
        }
    }

    public CategoryBean save(CategoryBean category) {
        if (category.getId() == 0) {
            // Insert new category
            return insert(category);
        } else {
            // Update existing category
            return update(category);
        }
    }

    private CategoryBean insert(CategoryBean category) {
        String sql = "INSERT INTO cafe_house.category (name, is_delete) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, category.getName());
            ps.setBoolean(2, category.isDelete());
            return ps;
        }, keyHolder);
        
        if (keyHolder.getKey() != null) {
            category.setId(keyHolder.getKey().intValue());
        }
        return category;
    }

    private CategoryBean update(CategoryBean category) {
        String sql = "UPDATE cafe_house.category SET name = ?, is_delete = ? WHERE id = ?";
        jdbcTemplate.update(sql, category.getName(), category.isDelete(), category.getId());
        return category;
    }

    public void deleteById(int id) {
        String sql = "UPDATE cafe_house.category SET is_delete = true WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM cafe_house.category WHERE name = ? AND is_delete = false";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name);
        return count != null && count > 0;
    }

    public boolean existsByNameAndIdNot(String name, int id) {
        String sql = "SELECT COUNT(*) FROM cafe_house.category WHERE name = ? AND id != ? AND is_delete = false";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name, id);
        return count != null && count > 0;
    }
    public List<CategoryBean> getAllCategories() {
        String sql = "SELECT * FROM category WHERE is_delete = false";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CategoryBean.class));
    }

    
    //new
    public List<CategoryBean> getDeletedCategories() {
        String sql = "SELECT * FROM cafe_house.category WHERE is_delete = true ORDER BY id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(CategoryBean.class));
    }

    // 2️⃣ Restore a deleted category
    public int restoreCategory(int id) {
        String sql = "UPDATE cafe_house.category SET is_delete = false WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
    
}
