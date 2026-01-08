package com.SpringBoost.cafe_house.Repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.SpringBoost.cafe_house.Model.PaymentMethodBean;

@Repository
public class PaymentMethodRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<PaymentMethodBean> getAllPayMethod() {
        String sql = "SELECT id, name FROM payment_method ORDER BY id ASC";
        return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> new PaymentMethodBean(rs.getInt("id"), rs.getString("name"))
        );
    }

    public PaymentMethodBean getPaymentMethodById(Integer id) {
        String sql = "SELECT id, name FROM payment_method WHERE id = ?";
        return jdbcTemplate.queryForObject(
            sql,
            (rs, rowNum) -> new PaymentMethodBean(rs.getInt("id"), rs.getString("name")),
            id
        );
    }

    public int insertPaymentMethod(PaymentMethodBean obj) {
        String sql = "INSERT INTO payment_method (name) VALUES (?)";
        return jdbcTemplate.update(sql, obj.getName());
    }

    public int updatePaymentMethod(PaymentMethodBean obj) {
        String sql = "UPDATE payment_method SET name = ? WHERE id = ?";
        return jdbcTemplate.update(sql, obj.getName(), obj.getId());
    }

    public int deletePaymentMethod(Integer id) {
        String sql = "DELETE FROM payment_method WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}
