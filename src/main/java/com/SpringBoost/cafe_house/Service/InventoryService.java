package com.SpringBoost.cafe_house.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.SpringBoost.cafe_house.Model.OrderDetailBean;
import com.SpringBoost.cafe_house.Repository.IngredientRepository;
import com.SpringBoost.cafe_house.Repository.MenuHasIngredientRepository;
import com.SpringBoost.cafe_house.Repository.OrderRepository;

import java.util.List;

@Service
@Transactional
public class InventoryService {

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private MenuHasIngredientRepository menuHasIngredientRepository;

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Deduct ingredients when an order is paid/completed
     */
    public boolean deductIngredientsForOrder(int orderId) {
        try {
            // Get all order items with quantities
            List<OrderDetailBean> orderItems = orderRepository.findOrderDetailsByOrderId(orderId);
            
            for (OrderDetailBean item : orderItems) {
                Integer menuId = item.getMenu();
                Integer quantity = item.getQuantity();
                
                // Get all ingredients for this menu item
                var menuIngredients = menuHasIngredientRepository.findIngredientsWithNamesByMenuId(menuId);
                
                for (var menuIngredient : menuIngredients) {
                    Integer ingredientId = menuIngredient.getIngredientId();
                    Integer requiredQuantity = quantity; // 1 ingredient unit per menu item
                    
                    // Check if sufficient stock exists
                    if (!ingredientRepository.hasSufficientStock(ingredientId, requiredQuantity)) {
                        String ingredientName = menuIngredient.getIngredientName();
                        throw new RuntimeException("Insufficient stock for '" + ingredientName + "'. Required: " + requiredQuantity + ", Available: " + ingredientRepository.getCurrentStockQuantity(ingredientId));
                    }
                    
                    // Deduct the stock
                    int updated = ingredientRepository.subtractStockQuantity(ingredientId, requiredQuantity);
                    if (updated == 0) {
                        throw new RuntimeException("Failed to deduct ingredient ID: " + ingredientId);
                    }
                }
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to deduct ingredients for order: " + orderId + " - " + e.getMessage(), e);
        }
    }

    /**
     * Check if all ingredients are available for an order
     */
    public boolean checkStockAvailability(int orderId) {
        List<OrderDetailBean> orderItems = orderRepository.findOrderDetailsByOrderId(orderId);
        
        for (OrderDetailBean item : orderItems) {
            Integer menuId = item.getMenu();
            Integer quantity = item.getQuantity();
            
            var menuIngredients = menuHasIngredientRepository.findIngredientsWithNamesByMenuId(menuId);
            
            for (var menuIngredient : menuIngredients) {
                Integer ingredientId = menuIngredient.getIngredientId();
                Integer currentStock = ingredientRepository.getCurrentStockQuantity(ingredientId);
                if (currentStock < quantity) {
                    return false;
                }
            }
        }
        return true;
    }
}