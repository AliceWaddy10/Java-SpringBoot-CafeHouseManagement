package com.SpringBoost.cafe_house.Repository;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.SpringBoost.cafe_house.Model.SupplierBean;

@Repository
public class SupplierRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public int saveSupplier(SupplierBean obj) {
        String sql = "INSERT INTO supplier(name, address, phone, email) VALUES (?, ?, ?, ?)";
        
        return jdbcTemplate.update(sql, 
            obj.getName(),
            obj.getAddress(),
            obj.getPhone(),
            obj.getEmail());
    }
    
    public List<SupplierBean> getAllSupplier() {
        String sql = "SELECT * FROM supplier ORDER BY name";
        return jdbcTemplate.query(sql, 
                (rs, rowNum) ->
            new SupplierBean(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("phone"),
                    rs.getString("email")));
    }
    
    // Search suppliers by name, address, phone, or email
    public List<SupplierBean> searchSuppliers(String searchTerm) {
        String sql = """
            SELECT * FROM supplier 
            WHERE name LIKE ? 
               OR address LIKE ? 
               OR phone LIKE ? 
               OR email LIKE ? 
            ORDER BY name
            """;
        
        String searchPattern = "%" + searchTerm + "%";
        
        return jdbcTemplate.query(sql, 
                (rs, rowNum) ->
            new SupplierBean(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("phone"),
                    rs.getString("email")),
            searchPattern, searchPattern, searchPattern, searchPattern);
    }
    
    public SupplierBean getById(Integer supId) {
        String sql = "SELECT * FROM supplier WHERE id = ?";
        
        SupplierBean obj = jdbcTemplate.queryForObject(sql, 
                (rs, rowNum) ->
            new SupplierBean(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("address"),
                    rs.getString("phone"),
                    rs.getString("email")),
            supId);
        return obj;
    }
    
    public int updateSupplier(SupplierBean obj) {
        String sql = "UPDATE supplier SET name = ?, address = ?, phone = ?, email = ? WHERE id = ?";
        
        return jdbcTemplate.update(sql,
                obj.getName(),
                obj.getAddress(),
                obj.getPhone(),
                obj.getEmail(),
                obj.getId());
    }
    
    public int deleteSupplier(Integer supId) {
        String sql = "DELETE FROM supplier WHERE id = ?";
        
        return jdbcTemplate.update(sql, supId);
    }
    
    // ADDED: For dropdown functionality (returns Map for Thymeleaf)
    public List<Map<String, Object>> findAll() {
        String sql = "SELECT id, name, address, phone, email FROM supplier ORDER BY name";
        return jdbcTemplate.queryForList(sql);
    }
    
    // ADDED: Simple dropdown with just id and name
    public List<Map<String, Object>> findAllSimple() {
        String sql = "SELECT id, name FROM supplier ORDER BY name";
        return jdbcTemplate.queryForList(sql);
    }
}
