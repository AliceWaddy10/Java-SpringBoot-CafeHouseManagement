package com.SpringBoost.cafe_house.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.SpringBoost.cafe_house.Model.PaymentBean;

@Repository
public class PaymentRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /* ======= CRUD & list ======= */

    public List<PaymentBean> getAllPayments() {
        String sql = "SELECT id, payment_method, date, `order`, amount FROM payment ORDER BY date DESC";
        return jdbcTemplate.query(sql, (RowMapper<PaymentBean>) (rs, rowNum) -> mapBean(rs));
    }

    public PaymentBean getPaymentById(Integer paymentId) {
        String sql = "SELECT id, payment_method, date, `order`, amount FROM payment WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> mapBean(rs), paymentId);
    }

    public int insertPayment(PaymentBean obj) {
        String sql = "INSERT INTO payment (payment_method, date, `order`, amount) VALUES (?, NOW(), ?, ?)";
        return jdbcTemplate.update(sql, obj.getPaymentMethod(), obj.getOrder(), obj.getAmount());
    }

    public List<PaymentBean> getPaymentsByOrder(Integer orderId) {
        String sql = "SELECT id, payment_method, date, `order`, amount FROM payment WHERE `order` = ? ORDER BY date DESC";
        return jdbcTemplate.query(sql, (RowMapper<PaymentBean>) (rs, rowNum) -> mapBean(rs), orderId);
    }

    /** JOIN with payment_method to get readable method name */
    public List<PaymentBean> getAllPaymentsWithMethodName() {
        String sql = """
            SELECT p.id,
                   p.payment_method,
                   p.date,
                   p.`order`,
                   p.amount,
                   pm.name AS payment_method_name
            FROM payment p
            JOIN payment_method pm ON pm.id = p.payment_method
            ORDER BY p.date DESC
        """;
        return jdbcTemplate.query(sql, (RowMapper<PaymentBean>) (rs, rowNum) -> {
            PaymentBean p = mapBean(rs);
            p.setPaymentMethodName(rs.getString("payment_method_name"));
            return p;
        });
    }

    /* ======= Aggregations ======= */

    /** Total revenue (all time) */
    public Double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM payment";
        return jdbcTemplate.queryForObject(sql, Double.class);
    }

    /** Sum of payments for the given calendar date (server local date) */
    public Double getTotalForDate(LocalDate date) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payment WHERE DATE(`date`) = ?";
        return jdbcTemplate.queryForObject(sql, Double.class, Date.valueOf(date));
    }

    /** Sum of payments for today (calendar day, server local time) */
    public Double getTotalForToday() {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payment WHERE DATE(`date`) = CURDATE()";
        return jdbcTemplate.queryForObject(sql, Double.class);
    }

    /** Last 7 calendar days totals (yyyy-MM-dd -> total) */
    public Map<String, Double> getDailyTotalsLast7() {
        String sql = """
            SELECT DATE(p.date) AS d, SUM(p.amount) AS total
            FROM payment p
            WHERE p.date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)
            GROUP BY d
            ORDER BY d
        """;

        Map<String, Double> out = new LinkedHashMap<>();
        jdbcTemplate.query(sql, (ResultSetExtractor<Void>) rs -> {
            while (rs.next()) {
                out.put(rs.getDate("d").toString(), rs.getDouble("total"));
            }
            return null;
        });

        // Fill missing days with 0
        LocalDate start = LocalDate.now().minusDays(6);
        for (int i = 0; i < 7; i++) {
            LocalDate d = start.plusDays(i);
            out.putIfAbsent(d.toString(), 0.0);
        }
        return out;
    }

    /** Last 12 months totals (yyyy-MM -> total) */
    public Map<String, Double> getMonthlyTotalsLast12() {
        String sql = """
            SELECT DATE_FORMAT(p.date, '%Y-%m') AS ym, SUM(p.amount) AS total
            FROM payment p
            WHERE p.date >= DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 11 MONTH)
            GROUP BY ym
            ORDER BY ym
        """;

        Map<String, Double> out = new LinkedHashMap<>();
        jdbcTemplate.query(sql, (ResultSetExtractor<Void>) rs -> {
            while (rs.next()) {
                out.put(rs.getString("ym"), rs.getDouble("total"));
            }
            return null;
        });
        return out;
    }

    /* ======= helper ======= */
    private PaymentBean mapBean(ResultSet rs) throws SQLException {
        PaymentBean p = new PaymentBean();
        p.setId(rs.getInt("id"));
        p.setPaymentMethod(rs.getInt("payment_method"));
        p.setDate(rs.getTimestamp("date").toLocalDateTime());
        p.setOrder(rs.getInt("order"));
        p.setAmount(rs.getDouble("amount"));
        return p;
    }
    public Double getTotalLast24Hours() {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payment WHERE `date` >= NOW() - INTERVAL 24 HOUR";
        return jdbcTemplate.queryForObject(sql, Double.class);
    }

}
