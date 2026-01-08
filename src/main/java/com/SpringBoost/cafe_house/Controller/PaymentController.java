package com.SpringBoost.cafe_house.Controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.SpringBoost.cafe_house.Model.PaymentBean;
import com.SpringBoost.cafe_house.Model.PaymentMethodBean;
import com.SpringBoost.cafe_house.Model.TableStatus;
import com.SpringBoost.cafe_house.Repository.PaymentMethodRepository;
import com.SpringBoost.cafe_house.Repository.PaymentRepository;
import com.SpringBoost.cafe_house.Repository.OrderRepository;
import com.SpringBoost.cafe_house.Repository.TableRepository;
import com.SpringBoost.cafe_house.Service.InventoryService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	@Autowired
	private PaymentRepository paymentRepository;
	@Autowired
	private PaymentMethodRepository paymentMethodRepository;
	@Autowired
	private OrderRepository orderRepository;
	@Autowired
	private TableRepository tableRepository;
	@Autowired
	private InventoryService inventoryService;

	@GetMapping("/methods")
	public List<PaymentMethodBean> getPaymentMethods() {
		return paymentMethodRepository.getAllPayMethod();
	}

	/**
	 * Pay an order -> mark items COMPLETED, free table if no more pending items at
	 * that table, and deduct ingredients
	 */
	@PostMapping(value = "/pay", consumes = "application/x-www-form-urlencoded")
	public ResponseEntity<?> payOrder(@RequestParam("orderId") Integer orderId, @RequestParam("amount") Double amount,
			@RequestParam("paymentMethod") Integer paymentMethodId) {
		if (orderId == null || amount == null || amount <= 0 || paymentMethodId == null) {
			return ResponseEntity.badRequest().body("Invalid payment data.");
		}

		// Check if order exists
		Map<String, Object> order = orderRepository.findOrderWithItems(orderId);
		if (order == null) {
			return ResponseEntity.status(404).body("Order not found.");
		}

		// Check stock availability before processing payment
		if (!inventoryService.checkStockAvailability(orderId)) {
			return ResponseEntity.badRequest().body(
				Map.of("status", "error", 
					   "message", "Cannot process payment: Insufficient ingredients stock for this order."));
		}

		// Process payment
		PaymentBean payment = new PaymentBean();
		payment.setOrder(orderId);
		payment.setAmount(amount);
		payment.setPaymentMethod(paymentMethodId);
		payment.setDate(java.time.LocalDateTime.now());

		int ins = paymentRepository.insertPayment(payment);
		if (ins <= 0)
			return ResponseEntity.status(500).body("Failed to record payment.");

		try {
			// Deduct ingredients from inventory
			inventoryService.deductIngredientsForOrder(orderId);
			
			// mark items completed (OK if already completed)
			orderRepository.updateOrderStatus(orderId, "COMPLETED");

			// free table if dine-in and no other pending items at this table
			boolean takeaway = toBoolean(order.get("takeaway"));
			Integer tableId = toInteger(order.get("tableId"));
			if (!takeaway && tableId != null && !orderRepository.existsPendingForTable(tableId)) {
				tableRepository.updateStatus(tableId, TableStatus.AVAILABLE);
			}

			return ResponseEntity.ok(Map.of("status", "success", "message",
					"Payment successful. Order completed, ingredients deducted, and table released if free.", "orderId", orderId));
					
		} catch (Exception e) {
			// If ingredient deduction fails, we should ideally rollback the payment
			// For simplicity, we'll just return an error
			return ResponseEntity.status(500).body(
				Map.of("status", "error", 
					   "message", "Payment recorded but failed to deduct ingredients: " + e.getMessage()));
		}
	}

	/* ===== Chart data (ONLY week & month) ===== */
	public record ChartSeries(List<String> labels, List<Double> data, String title) {
	}

	@GetMapping("/stats")
	public ResponseEntity<ChartSeries> getStats(@RequestParam(defaultValue = "week") String range) {
		range = range.toLowerCase(Locale.ROOT);
		List<String> labels = new ArrayList<>();
		List<Double> data = new ArrayList<>();
		String title;

		if ("month".equals(range)) {
			Map<String, Double> map = paymentRepository.getMonthlyTotalsLast12();
			DateTimeFormatter ymFmt = DateTimeFormatter.ofPattern("yyyy-MM");
			DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("MMM yyyy");

			YearMonth start = YearMonth.now().minusMonths(11);
			for (int i = 0; i < 12; i++) {
				YearMonth ym = start.plusMonths(i);
				String key = ym.format(ymFmt);
				labels.add(ym.atDay(1).format(labelFmt));
				data.add(map.getOrDefault(key, 0.0));
			}
			title = "Monthly Sales (Ks)";
		} else {
			Map<String, Double> map = paymentRepository.getDailyTotalsLast7();
			LocalDate start = LocalDate.now().minusDays(6);
			DateTimeFormatter lab = DateTimeFormatter.ofPattern("EEE");

			for (int i = 0; i < 7; i++) {
				LocalDate d = start.plusDays(i);
				labels.add(lab.format(d));
				data.add(map.getOrDefault(d.toString(), 0.0));
			}
			title = "Daily Sales (Ks)";
		}

		return ResponseEntity.ok(new ChartSeries(labels, data, title));
	}

	/* helpers */
	private static boolean toBoolean(Object o) {
		if (o == null)
			return false;
		if (o instanceof Boolean b)
			return b;
		if (o instanceof Number n)
			return n.intValue() != 0;
		return Boolean.parseBoolean(String.valueOf(o));
	}

	private static Integer toInteger(Object o) {
		if (o == null)
			return null;
		if (o instanceof Number n)
			return n.intValue();
		try {
			return Integer.valueOf(String.valueOf(o));
		} catch (Exception e) {
			return null;
		}
	}
}