package com.SpringBoost.cafe_house.Repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import com.SpringBoost.cafe_house.Model.OrderBean;
import com.SpringBoost.cafe_house.Model.OrderDetailBean;

@Repository
public class OrderRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** Overall order status computed with EXISTS on pending items */
    public List<Map<String, Object>> findAllOrders() {
        String sql = """
            SELECT 
                o.id,
                o.order_time AS orderTime,
                o.is_takeaway AS takeaway,
                o.`table` AS tableId,
                CASE 
                  WHEN EXISTS (
                       SELECT 1 FROM order_detail od 
                       WHERE od.`order` = o.id AND od.status = 'PENDING'
                  ) THEN 'PENDING'
                  ELSE 'COMPLETED'
                END AS status,
                COALESCE(
                    (SELECT SUM(od.quantity * od.price) 
                       FROM order_detail od 
                      WHERE od.`order` = o.id),
                    0
                ) AS total
            FROM `order` o
            ORDER BY o.order_time DESC
        """;
        return jdbcTemplate.queryForList(sql);
    }

    public Map<String, Object> findOrderWithItems(int id) {
        String sql = """
            SELECT 
                o.id AS id,
                o.`table` AS tableId,
                o.is_takeaway AS takeaway,
                o.order_time AS createdAt,
                JSON_ARRAYAGG(
                    JSON_OBJECT(
                        'menu', d.menu,
                        'menuName', m.name,
                        'quantity', d.quantity,
                        'price', d.price,
                        'status', d.status
                    )
                ) AS items
            FROM `order` o
            JOIN order_detail d ON o.id = d.`order`
            JOIN menu m ON d.menu = m.id
            WHERE o.id = ?
            GROUP BY o.id, o.`table`, o.is_takeaway, o.order_time
        """;
        List<Map<String,Object>> list = jdbcTemplate.queryForList(sql, id);
        return list.isEmpty() ? null : list.get(0);
    }

    // (Used by views – unchanged)
    public Map<String, Object> findOrdersWithItems(int id) {
        String sql = """
            SELECT 
                o.id AS id,
                o.`table` AS tableId,
                o.is_takeaway AS takeaway,
                o.order_time AS orderTime,
                COALESCE((SELECT JSON_ARRAYAGG(
                        JSON_OBJECT(
                            'menuName', COALESCE(m.name, 'Unknown'),
                            'quantity', d.quantity,
                            'price', d.price
                        )
                    )
                    FROM order_detail d
                    LEFT JOIN menu m ON d.menu = m.id
                    WHERE d.`order` = o.id
                ), '[]') AS items
            FROM `order` o
            WHERE o.id = ?
        """;
        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, id);
        if (list.isEmpty()) return null;

        Map<String, Object> order = list.get(0);
        try {
            ObjectMapper mapper = new ObjectMapper();
            String json = order.get("items").toString();
            List<Map<String, Object>> items = mapper.readValue(json, new TypeReference<>() {});
            order.put("items", items);
        } catch (Exception e) {
            order.put("items", new ArrayList<>());
        }
        return order;
    }

    public int insertOrder(OrderBean order) {
        String sql = "INSERT INTO `order` (order_time, `table`, is_takeaway) VALUES (NOW(), ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            if (order.getTable() != null) ps.setInt(1, order.getTable());
            else ps.setNull(1, Types.INTEGER);
            ps.setBoolean(2, order.isTakeaway());
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public void insertOrderDetails(int orderId, List<OrderDetailBean> details) {
        String sql = "INSERT INTO order_detail (`order`, menu, quantity, status, price) VALUES (?, ?, ?, ?, ?)";
        for (OrderDetailBean d : details) {
            jdbcTemplate.update(sql, orderId, d.getMenu(), d.getQuantity(), d.getStatus(), d.getPrice());
        }
    }

    public List<Map<String, Object>> findPendingOrders() {
        String sql = """
            SELECT 
                o.id AS id,
                o.`table` AS tableId,
                o.is_takeaway AS takeaway,
                o.order_time AS createdAt,
                JSON_ARRAYAGG(
                    JSON_OBJECT(
                        'menuName', m.name,
                        'quantity', d.quantity,
                        'price', d.price
                    )
                ) AS items
            FROM `order` o
            JOIN order_detail d ON o.id = d.`order`
            JOIN menu m ON d.menu = m.id
            WHERE d.status = 'PENDING'
            GROUP BY o.id, o.`table`, o.is_takeaway, o.order_time
            ORDER BY o.order_time DESC
        """;
        return jdbcTemplate.queryForList(sql);
    }

    /** Bulk update all items in an order */
    public int updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE order_detail SET status = ? WHERE `order` = ?";
        return jdbcTemplate.update(sql, status, orderId);
    }

    /** Update a single item (menu) in an order */
    public int updateOrderDetailStatus(int orderId, int menuId, String status) {
        String sql = "UPDATE order_detail SET status = ? WHERE `order` = ? AND menu = ?";
        return jdbcTemplate.update(sql, status, orderId, menuId);
    }

    public int deleteOrder(int orderId) {
        jdbcTemplate.update("DELETE FROM order_detail WHERE `order` = ?", orderId);
        return jdbcTemplate.update("DELETE FROM `order` WHERE id = ?", orderId);
    }

    public int deleteOrderDetailsByOrder(int orderId) {
        String sql = "DELETE FROM order_detail WHERE `order` = ?";
        return jdbcTemplate.update(sql, orderId);
    }

    @Transactional
    public void replaceOrder(int orderId, Integer table, Boolean isTakeaway, List<OrderDetailBean> details) {
        String upd = "UPDATE `order` SET `table` = ?, is_takeaway = ? WHERE id = ?";
        jdbcTemplate.update(upd, table, isTakeaway, orderId);
        deleteOrderDetailsByOrder(orderId);
        String ins = "INSERT INTO order_detail (`order`, menu, quantity, status, price) VALUES (?, ?, ?, ?, ?)";
        for (OrderDetailBean d : details) {
            jdbcTemplate.update(ins, orderId, d.getMenu(), d.getQuantity(), d.getStatus(), d.getPrice());
        }
    }

    /** Any PENDING items exist for a given table (across its orders)? */
    public boolean existsPendingForTable(Integer tableId) {
        if (tableId == null) return false;
        String sql = """
            SELECT EXISTS(
                SELECT 1
                FROM `order` o
                JOIN order_detail d ON d.`order` = o.id
                WHERE o.`table` = ?
                  AND d.status = 'PENDING'
                LIMIT 1
            )
        """;
        Integer exists = jdbcTemplate.queryForObject(sql, Integer.class, tableId);
        return exists != null && exists == 1;
    }

    /** This order still has any pending items? */
    public boolean orderHasPendingItems(int orderId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM order_detail WHERE `order` = ? AND status = 'PENDING')";
        Integer exists = jdbcTemplate.queryForObject(sql, Integer.class, orderId);
        return exists != null && exists == 1;
    }
    
    /** Get all order details for a specific order - CORRECTED VERSION */
    public List<OrderDetailBean> findOrderDetailsByOrderId(int orderId) {
        String sql = "SELECT `order` as `order`, menu, quantity, status, price " +
                     "FROM order_detail WHERE `order` = ?";
        return jdbcTemplate.query(sql, 
            new org.springframework.jdbc.core.BeanPropertyRowMapper<>(OrderDetailBean.class), 
            orderId);
    }
}