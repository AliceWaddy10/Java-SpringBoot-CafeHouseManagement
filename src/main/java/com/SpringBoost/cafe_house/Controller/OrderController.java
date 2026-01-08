package com.SpringBoost.cafe_house.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.SpringBoost.cafe_house.Model.OrderBean;
import com.SpringBoost.cafe_house.Model.OrderDetailBean;
import com.SpringBoost.cafe_house.Model.TableStatus;
import com.SpringBoost.cafe_house.Repository.OrderRepository;
import com.SpringBoost.cafe_house.Repository.TableRepository;
import com.SpringBoost.cafe_house.Service.InventoryService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired private OrderRepository orderRepo;
    @Autowired private TableRepository tableRepo;
    @Autowired private InventoryService inventoryService;

    @PostMapping(value = "/create", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<String> createOrder(
            @RequestParam(required = false) Integer table,
            @RequestParam boolean takeaway,
            @RequestParam List<Integer> menu,
            @RequestParam List<Integer> quantity,
            @RequestParam List<String> status,
            @RequestParam List<Double> price
    ) {
        if (!(menu.size() == quantity.size() && menu.size() == status.size() && menu.size() == price.size())) {
            return ResponseEntity.badRequest().body("Invalid items arrays");
        }

        OrderBean order = new OrderBean();
        order.setTable(takeaway ? null : table);
        order.setTakeaway(takeaway);

        int orderId = orderRepo.insertOrder(order);

        ArrayList<OrderDetailBean> details = new ArrayList<>();
        for (int i = 0; i < menu.size(); i++) {
            OrderDetailBean d = new OrderDetailBean();
            d.setMenu(menu.get(i));
            d.setQuantity(quantity.get(i));
            d.setStatus(status.get(i));
            d.setPrice(price.get(i));
            details.add(d);
        }
        orderRepo.insertOrderDetails(orderId, details);

        // Occupy table for dine-in
        if (!takeaway && table != null) {
            tableRepo.updateStatus(table, TableStatus.OCCUPIED);
        }

        return ResponseEntity.ok("✅ Order created successfully with ID: " + orderId);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Map<String, Object>>> getPendingOrders() {
        return ResponseEntity.ok(orderRepo.findPendingOrders());
    }

    /** Complete an order -> free table if no more pending items at this table */
    @PutMapping("/{orderId}/complete")
    public ResponseEntity<String> markOrderComplete(@PathVariable int orderId) {
        Map<String, Object> order = orderRepo.findOrderWithItems(orderId);
        if (order == null) {
            return ResponseEntity.status(404).body("⚠️ Order not found");
        }

        // Check stock availability before completing order
        if (!inventoryService.checkStockAvailability(orderId)) {
            return ResponseEntity.badRequest().body("❌ Insufficient ingredients stock to complete this order");
        }

        try {
            // Deduct ingredients first
            inventoryService.deductIngredientsForOrder(orderId);
            
            // Then mark order as completed
            orderRepo.updateOrderStatus(orderId, "COMPLETED");

            boolean takeaway = toBoolean(order.get("takeaway"));
            Integer tableId = toInteger(order.get("tableId"));

            if (!takeaway && tableId != null && !orderRepo.existsPendingForTable(tableId)) {
                tableRepo.updateStatus(tableId, TableStatus.AVAILABLE);
            }

            return ResponseEntity.ok("✅ Order " + orderId + " marked as completed and ingredients deducted.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("❌ Error completing order: " + e.getMessage());
        }
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable int orderId) {
        Map<String, Object> order = orderRepo.findOrderWithItems(orderId);
        if (order == null) return ResponseEntity.status(404).body("Order not found");
        return ResponseEntity.ok(order);
    }

    /** Replace order lines (existing behavior preserved) */
    @PutMapping(value = "/{orderId}", consumes = "application/x-www-form-urlencoded")
    @Transactional
    public ResponseEntity<?> updateOrder(
            @PathVariable int orderId,
            @RequestParam(required = false) Integer table,
            @RequestParam boolean takeaway,
            @RequestParam List<Integer> menu,
            @RequestParam List<Integer> quantity,
            @RequestParam List<String> status,
            @RequestParam List<Double> price
    ) {
        Map<String, Object> existing = orderRepo.findOrderWithItems(orderId);
        if (existing == null) return ResponseEntity.status(404).body("Order not found");

        if (!(menu.size() == quantity.size() && menu.size() == status.size() && menu.size() == price.size())) {
            return ResponseEntity.badRequest().body("Invalid items arrays");
        }

        ArrayList<OrderDetailBean> details = new ArrayList<>();
        for (int i = 0; i < menu.size(); i++) {
            OrderDetailBean d = new OrderDetailBean();
            d.setMenu(menu.get(i));
            d.setQuantity(quantity.get(i));
            d.setStatus(status.get(i));
            d.setPrice(price.get(i));
            details.add(d);
        }

        Integer newTable = takeaway ? null : table;
        orderRepo.replaceOrder(orderId, newTable, takeaway, details);

        boolean wasTakeaway = toBoolean(existing.get("takeaway"));
        Integer oldTable = toInteger(existing.get("tableId"));

        // Free old table only if it has no pending orders now
        if (!wasTakeaway && oldTable != null
                && (newTable == null || !oldTable.equals(newTable))
                && !orderRepo.existsPendingForTable(oldTable)) {
            tableRepo.updateStatus(oldTable, TableStatus.AVAILABLE);
        }

        // Occupy the new table if dine-in
        if (!takeaway && newTable != null) {
            tableRepo.updateStatus(newTable, TableStatus.OCCUPIED);
        }

        return ResponseEntity.ok("✅ Order " + orderId + " updated");
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<?> deleteOrderById(@PathVariable int orderId) {
        Map<String, Object> order = orderRepo.findOrderWithItems(orderId); // capture first
        int affected = orderRepo.deleteOrder(orderId);
        if (affected == 0) return ResponseEntity.status(404).body("Order not found");

        if (order != null) {
            boolean takeaway = toBoolean(order.get("takeaway"));
            Integer tableId = toInteger(order.get("tableId"));
            if (!takeaway && tableId != null && !orderRepo.existsPendingForTable(tableId)) {
                tableRepo.updateStatus(tableId, TableStatus.AVAILABLE);
            }
        }
        return ResponseEntity.ok("✅ Order deleted");
    }

    /** Add items -> mark PENDING and set table OCCUPIED for dine-in */
    @PostMapping(value = "/{orderId}/items/add", consumes = "application/x-www-form-urlencoded")
    @Transactional
    public ResponseEntity<?> addItemsToOrder(
            @PathVariable int orderId,
            @RequestParam List<Integer> menu,
            @RequestParam List<Integer> quantity,
            @RequestParam List<Double> price
    ) {
        Map<String, Object> order = orderRepo.findOrderWithItems(orderId);
        if (order == null) return ResponseEntity.status(404).body("Order not found");

        if (!(menu.size() == quantity.size() && menu.size() == price.size())) {
            return ResponseEntity.badRequest().body("Invalid items arrays");
        }

        ArrayList<OrderDetailBean> details = new ArrayList<>();
        for (int i = 0; i < menu.size(); i++) {
            OrderDetailBean d = new OrderDetailBean();
            d.setMenu(menu.get(i));
            d.setQuantity(quantity.get(i));
            d.setStatus("PENDING");     // new items are pending
            d.setPrice(price.get(i));
            details.add(d);
        }
        orderRepo.insertOrderDetails(orderId, details);

        boolean takeaway = toBoolean(order.get("takeaway"));
        Integer tableId = toInteger(order.get("tableId"));
        if (!takeaway && tableId != null) {
            tableRepo.updateStatus(tableId, TableStatus.OCCUPIED);
        }

        return ResponseEntity.ok("✅ Items added and table occupied (if dine-in).");
    }

    /* -------- helpers -------- */
    private static boolean toBoolean(Object o) {
        if (o == null) return false;
        if (o instanceof Boolean b) return b;
        if (o instanceof Number n) return n.intValue() != 0;
        return Boolean.parseBoolean(String.valueOf(o));
    }

    private static Integer toInteger(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.intValue();
        try { return Integer.valueOf(String.valueOf(o)); } catch (Exception e) { return null; }
    }
}