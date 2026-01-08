package com.SpringBoost.cafe_house.Repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.SpringBoost.cafe_house.Model.RoleBean;

@Repository
public class RoleRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<RoleBean> getAllRoles() {
        String sql = "SELECT * FROM role";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            RoleBean role = new RoleBean();
            role.setId(rs.getInt("id"));
            role.setName(rs.getString("name"));
            return role;
        });
    }

    public RoleBean getRoleById(int id) {
        String sql = "SELECT * FROM role WHERE id = ?";
        List<RoleBean> roles = jdbcTemplate.query(sql, new Object[]{id}, (rs, rowNum) -> {
            RoleBean role = new RoleBean();
            role.setId(rs.getInt("id"));
            role.setName(rs.getString("name"));
            return role;
        });
        return roles.isEmpty() ? null : roles.get(0);
    }
}
