package com.SpringBoost.cafe_house.Controller;

import com.SpringBoost.cafe_house.Repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderRepository orderRepo;

    @GetMapping("/list")
    public String listOrders(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {

        List<Map<String, Object>> allOrders = orderRepo.findAllOrders();

        // Calculate start and end indexes for pagination
        int start = page * size;
        int end = Math.min(start + size, allOrders.size());

        List<Map<String, Object>> pagedOrders;
        if (start <= end) {
            pagedOrders = allOrders.subList(start, end);
        } else {
            pagedOrders = List.of(); // empty list if out of bounds
        }

        int totalPages = (int) Math.ceil((double) allOrders.size() / size);

        model.addAttribute("orders", pagedOrders);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalOrders", allOrders.size());

        return "orders/order-list";
    }


    @GetMapping("/{id}")
    public String orderDetails(@PathVariable("id") Integer id, Model model) {
        Map<String, Object> order = orderRepo.findOrdersWithItems(id);
        if (order == null) {
            return "redirect:/admin/orders/list?error=Order+not+found";
        }

        double subtotal = 0.0;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) order.get("items");
        if (items != null) {
            for (Map<String, Object> item : items) {
                double price = Double.parseDouble(String.valueOf(item.get("price")));
                int quantity = Integer.parseInt(String.valueOf(item.get("quantity")));
                subtotal += price * quantity;
            }
        }
        double tax = subtotal * 0.10;
        double total = subtotal + tax;

        model.addAttribute("order", order);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("tax", tax);
        model.addAttribute("total", total);
        return "orders/order-details";
    }
}
