package com.SpringBoost.cafe_house.Repository;

import com.SpringBoost.cafe_house.Model.PurchaseOrderDetailBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

@Repository
public class PurchaseOrderDetailRepository {

    private final JdbcTemplate jdbc;

    public PurchaseOrderDetailRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<PurchaseOrderDetailBean> DETAIL_MAPPER = (rs, i) -> {
        PurchaseOrderDetailBean b = new PurchaseOrderDetailBean();
        b.setId(rs.getInt("id"));
        b.setIngredientId(rs.getInt("ingredient_id"));
        b.setQuantity(rs.getInt("quantity"));
        b.setUnitPrice(rs.getBigDecimal("unit_price"));
        b.setSupplierId(rs.getInt("supplier_id"));
        b.setPurchaseInvoiceId(rs.getInt("purchase_invoice_id"));
        return b;
    };

    public PurchaseOrderDetailBean getById(Integer id) {
        String sql = """
            SELECT id, ingredient_id, quantity, unit_price, supplier_id, purchase_invoice_id
            FROM purchase_order_detail
            WHERE id = ?
        """;
        return jdbc.queryForObject(sql, DETAIL_MAPPER, id);
    }

    public List<PurchaseOrderDetailBean> getByInvoiceId(Integer invoiceId) {
        String sql = """
            SELECT id, ingredient_id, quantity, unit_price, supplier_id, purchase_invoice_id
            FROM purchase_order_detail
            WHERE purchase_invoice_id = ?
            ORDER BY id
        """;
        return jdbc.query(sql, DETAIL_MAPPER, invoiceId);
    }

    public int savePurchaseOrderDetail(PurchaseOrderDetailBean d) {
        String sql = """
            INSERT INTO purchase_order_detail
                (ingredient_id, quantity, unit_price, supplier_id, purchase_invoice_id)
            VALUES (?, ?, ?, ?, ?)
        """;
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, d.getIngredientId());
            ps.setInt(2, d.getQuantity());
            ps.setBigDecimal(3, d.getUnitPrice());
            ps.setInt(4, d.getSupplierId());
            ps.setInt(5, d.getPurchaseInvoiceId());
            return ps;
        }, kh);
        if (kh.getKey() != null) d.setId(kh.getKey().intValue());
        return d.getId() == null ? 0 : d.getId();
    }

    public int updatePurchaseOrderDetail(PurchaseOrderDetailBean d) {
        String sql = """
            UPDATE purchase_order_detail
               SET ingredient_id = ?,
                   quantity      = ?,
                   unit_price    = ?,
                   supplier_id   = ?,
                   purchase_invoice_id = ?
             WHERE id = ?
        """;
        return jdbc.update(sql,
                d.getIngredientId(),
                d.getQuantity(),
                d.getUnitPrice(),
                d.getSupplierId(),
                d.getPurchaseInvoiceId(),
                d.getId());
    }

    public int deletePurchaseOrderDetail(Integer id) {
        return jdbc.update("DELETE FROM purchase_order_detail WHERE id = ?", id);
    }

    // For list screens with names; unit is constant 'pc' for display
    public List<Map<String, Object>> getPurchaseOrderDetailsWithNames() {
        String sql = """
            SELECT pod.id,
                   pod.purchase_invoice_id,
                   i.name  AS ingredient_name,
                   pod.quantity,
                   'pc'    AS unit_name,
                   pod.unit_price,
                   s.name  AS supplier_name
            FROM purchase_order_detail pod
            JOIN ingredient i ON i.id = pod.ingredient_id
            JOIN supplier  s ON s.id = pod.supplier_id
            ORDER BY pod.id DESC
        """;
        return jdbc.queryForList(sql);
    }
}
