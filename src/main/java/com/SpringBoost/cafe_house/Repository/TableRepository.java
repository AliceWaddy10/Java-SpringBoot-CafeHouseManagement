package com.SpringBoost.cafe_house.Repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.SpringBoost.cafe_house.Model.TableBean;
import com.SpringBoost.cafe_house.Model.TableStatus;

@Repository
public class TableRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public int insertTable(TableBean table) {
        String sql = "INSERT INTO `cafe_house`.`table` (name, status, is_delete) VALUES (?, ?, ?)";
        return jdbcTemplate.update(sql,
            table.getName(),
            table.getStatus() != null ? table.getStatus().name() : TableStatus.AVAILABLE.name(),
            table.isIsdelete() ? 1 : 0
        );
    }

    public int editTable(TableBean table) {
        String sql = "UPDATE `cafe_house`.`table` SET name = ?, status = ? WHERE id = ?";
        return jdbcTemplate.update(sql,
            table.getName(),
            table.getStatus() != null ? table.getStatus().name() : TableStatus.AVAILABLE.name(),
            table.getId()
        );
    }

    public int deleteTable(int id) {
        String sql = "UPDATE `cafe_house`.`table` SET is_delete = 1 WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public int recallTable(int id) {
        String sql = "UPDATE `cafe_house`.`table` SET is_delete = 0 WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    public TableBean findById(int id) {
        String sql = "SELECT * FROM `cafe_house`.`table` WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new TableBean(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getBoolean("is_delete"),
            rs.getString("status") != null ? TableStatus.valueOf(rs.getString("status")) : TableStatus.AVAILABLE
        ), id);
    }

    public List<TableBean> findAll() {
        String sql = "SELECT * FROM `cafe_house`.`table` WHERE is_delete = 0 ORDER BY id ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new TableBean(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getBoolean("is_delete"),
            rs.getString("status") != null ? TableStatus.valueOf(rs.getString("status")) : TableStatus.AVAILABLE
        ));
    }

    public List<TableBean> findDeleted() {
        String sql = "SELECT * FROM `cafe_house`.`table` WHERE is_delete = 1 ORDER BY id ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new TableBean(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getBoolean("is_delete"),
            rs.getString("status") != null ? TableStatus.valueOf(rs.getString("status")) : TableStatus.AVAILABLE
        ));
    }

    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM `cafe_house`.`table` WHERE LOWER(name) = LOWER(?) AND is_delete = 0";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name);
        return count != null && count > 0;
    }

    /** Update only status */
    public int updateStatus(int id, TableStatus status) {
        String sql = "UPDATE `cafe_house`.`table` SET status = ? WHERE id = ?";
        return jdbcTemplate.update(sql, status.name(), id);
    }
}
