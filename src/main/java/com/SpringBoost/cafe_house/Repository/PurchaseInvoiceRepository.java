package com.SpringBoost.cafe_house.Repository;

import com.SpringBoost.cafe_house.Model.PurchaseInvoiceBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public class PurchaseInvoiceRepository {

    private final JdbcTemplate jdbc;

    public PurchaseInvoiceRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<PurchaseInvoiceBean> INVOICE_MAPPER = (rs, i) -> {
        PurchaseInvoiceBean b = new PurchaseInvoiceBean();
        b.setId(rs.getInt("id"));
        b.setDate(rs.getTimestamp("date").toLocalDateTime());
        b.setTotalAmount(rs.getBigDecimal("total_amount"));
        b.setInvoiceNo(rs.getString("invoice_no"));
        return b;
    };

    public List<PurchaseInvoiceBean> findAllInvoices() {
        String sql = "SELECT id, date, total_amount, invoice_no FROM purchase_invoice ORDER BY id DESC";
        return jdbc.query(sql, INVOICE_MAPPER);
    }

    public PurchaseInvoiceBean getById(Integer id) {
        String sql = "SELECT id, date, total_amount, invoice_no FROM purchase_invoice WHERE id = ?";
        return jdbc.queryForObject(sql, INVOICE_MAPPER, id);
    }

    public Integer savePurchaseInvoice(PurchaseInvoiceBean b) {
        String sql = "INSERT INTO purchase_invoice (date, total_amount, invoice_no) VALUES (?, ?, ?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setTimestamp(1, java.sql.Timestamp.valueOf(b.getDate() != null ? b.getDate() : LocalDateTime.now()));
            ps.setBigDecimal(2, b.getTotalAmount());
            ps.setString(3, b.getInvoiceNo());
            return ps;
        }, kh);
        return kh.getKey() != null ? kh.getKey().intValue() : null;
    }

    public int updatePurchaseInvoice(PurchaseInvoiceBean b) {
        String sql = "UPDATE purchase_invoice SET date = ?, total_amount = ?, invoice_no = ? WHERE id = ?";
        return jdbc.update(sql,
                java.sql.Timestamp.valueOf(b.getDate()),
                b.getTotalAmount(),
                b.getInvoiceNo(),
                b.getId());
    }

    public int deletePurchaseInvoice(Integer id) {
        return jdbc.update("DELETE FROM purchase_invoice WHERE id = ?", id);
    }

    public boolean invoiceNumberExists(String invoiceNo) {
        Integer c = jdbc.queryForObject("SELECT COUNT(*) FROM purchase_invoice WHERE invoice_no = ?", Integer.class, invoiceNo);
        return c != null && c > 0;
    }

    public boolean invoiceNumberExistsForUpdate(String invoiceNo, Integer excludeId) {
        Integer c = jdbc.queryForObject(
                "SELECT COUNT(*) FROM purchase_invoice WHERE invoice_no = ? AND id <> ?",
                Integer.class, invoiceNo, excludeId);
        return c != null && c > 0;
    }

    /**
     * Used by the invoice details page.
     * Now includes computed column `line_total` to avoid Thymeleaf NPEs.
     * Unit is a fixed 'pc' for display.
     */
    public List<Map<String, Object>> getPurchaseOrderDetailsByInvoiceId(Integer invoiceId) {
        String sql = """
            SELECT
                pod.id,
                i.name                          AS ingredient_name,
                pod.quantity,
                'pc'                             AS unit_name,
                pod.unit_price,
                s.name                           AS supplier_name,
                (pod.quantity * pod.unit_price)  AS line_total
            FROM purchase_order_detail pod
            JOIN ingredient i ON i.id = pod.ingredient_id
            JOIN supplier  s ON s.id = pod.supplier_id
            WHERE pod.purchase_invoice_id = ?
            ORDER BY pod.id
        """;
        return jdbc.queryForList(sql, invoiceId);
    }
}
