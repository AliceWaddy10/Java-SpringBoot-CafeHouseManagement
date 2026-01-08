package com.SpringBoost.cafe_house.Controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.SpringBoost.cafe_house.Model.PurchaseInvoiceBean;
import com.SpringBoost.cafe_house.Model.PurchaseOrderDetailBean;
import com.SpringBoost.cafe_house.Repository.PurchaseInvoiceRepository;
import com.SpringBoost.cafe_house.Repository.PurchaseOrderDetailRepository;
import com.SpringBoost.cafe_house.Repository.IngredientRepository;
import com.SpringBoost.cafe_house.Repository.SupplierRepository;

@Controller
@RequestMapping("/purchase")
public class PurchaseInvoiceController {

    @Autowired
    private PurchaseInvoiceRepository purchaseInvoiceRepository;

    @Autowired
    private PurchaseOrderDetailRepository purchaseOrderDetailRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    // ---------- List ----------
    @GetMapping("/invoice-list")
    public String showPurchaseInvoices(Model model) {
        try {
            List<PurchaseInvoiceBean> invoices = purchaseInvoiceRepository.findAllInvoices();
            model.addAttribute("invoices", invoices);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading purchase invoices: " + e.getMessage());
            model.addAttribute("invoices", new ArrayList<>());
        }
        return "purchase/invoice-list";
    }

    // ---------- Create form ----------
    @GetMapping("/invoice-create")
    public String showCreateInvoiceForm(Model model) {
        try {
            PurchaseInvoiceBean invoice = new PurchaseInvoiceBean();
            invoice.setDate(LocalDateTime.now());
            invoice.setInvoiceNo(null);
            model.addAttribute("invoice", invoice);

            model.addAttribute("ingredients", ingredientRepository.findAllWithStock());
            model.addAttribute("suppliers",   supplierRepository.findAll());
            // no postedDetails by default
            return "purchase/invoice-create";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading form data: " + e.getMessage());
            return "redirect:/purchase/invoice-list";
        }
    }

    // ---------- Edit form ----------
    @GetMapping("/invoice-edit/{id}")
    public String showEditInvoiceForm(@PathVariable Integer id, Model model) {
        try {
            PurchaseInvoiceBean invoice = purchaseInvoiceRepository.getById(id);
            if (invoice == null) {
                model.addAttribute("error", "Invoice not found with ID: " + id);
                return "redirect:/purchase/invoice-list";
            }
            List<PurchaseOrderDetailBean> orderDetails = purchaseOrderDetailRepository.getByInvoiceId(id);
            model.addAttribute("invoice", invoice);
            model.addAttribute("orderDetails", orderDetails);
            model.addAttribute("ingredients", ingredientRepository.findAllWithStock());
            model.addAttribute("suppliers",   supplierRepository.findAll());
            return "purchase/invoice-edit";
        } catch (Exception e) {
            model.addAttribute("error", "Invoice not found: " + e.getMessage());
            return "redirect:/purchase/invoice-list";
        }
    }

    // ---------- Details ----------
    @GetMapping("/invoice-details/{id}")
    public String viewInvoiceDetails(@PathVariable Integer id, Model model) {
        try {
            PurchaseInvoiceBean invoice = purchaseInvoiceRepository.getById(id);
            if (invoice == null) {
                model.addAttribute("error", "Invoice not found with ID: " + id);
                return "redirect:/purchase/invoice-list";
            }
            List<Map<String, Object>> orderDetails = purchaseInvoiceRepository.getPurchaseOrderDetailsByInvoiceId(id);
            model.addAttribute("invoice", invoice);
            model.addAttribute("orderDetails", orderDetails);
            return "purchase/invoice-details";
        } catch (Exception e) {
            model.addAttribute("error", "Invoice not found: " + e.getMessage());
            return "redirect:/purchase/invoice-list";
        }
    }

    // ---------- Save (CREATE) ----------
    @PostMapping("/invoice-save")
    public String savePurchaseInvoice(
            @ModelAttribute("invoice") PurchaseInvoiceBean invoice,
            @RequestParam(value = "ingredientIds", required = false) List<Integer> ingredientIds,
            @RequestParam(value = "quantities",   required = false) List<Integer> quantities,
            @RequestParam(value = "unitPrices",   required = false) List<BigDecimal> unitPrices,
            @RequestParam(value = "supplierIds",  required = false) List<Integer> supplierIds,
            Model model,
            RedirectAttributes redirect) {

        try {
            if (invoice.getDate() == null) invoice.setDate(LocalDateTime.now());

            if (invoice.getInvoiceNo() == null || invoice.getInvoiceNo().trim().isEmpty()) {
                model.addAttribute("error", "Invoice number is required.");
                return prepareCreateView(model, invoice, ingredientIds, quantities, unitPrices, supplierIds);
            }

            final String invoiceNo = invoice.getInvoiceNo().trim();
            invoice.setInvoiceNo(invoiceNo);

            // duplicate number -> stay on page and keep user data
            if (purchaseInvoiceRepository.invoiceNumberExists(invoiceNo)) {
                model.addAttribute("error", "Invoice number '" + invoiceNo + "' already exists.");
                return prepareCreateView(model, invoice, ingredientIds, quantities, unitPrices, supplierIds);
            }

            if (ingredientIds == null || ingredientIds.isEmpty()
                    || ingredientIds.stream().allMatch(v -> v == null)) {
                model.addAttribute("error", "Please add at least one order detail item.");
                return prepareCreateView(model, invoice, ingredientIds, quantities, unitPrices, supplierIds);
            }

            BigDecimal total = BigDecimal.ZERO;
            int valid = 0;
            List<String> errors = new ArrayList<>();

            for (int i = 0; i < ingredientIds.size(); i++) {
                Integer ing = ingredientIds.get(i);
                Integer qty = (quantities != null && i < quantities.size()) ? quantities.get(i) : null;
                BigDecimal up = (unitPrices != null && i < unitPrices.size()) ? unitPrices.get(i) : null;
                Integer sup = (supplierIds != null && i < supplierIds.size()) ? supplierIds.get(i) : null;

                if (ing != null && qty != null && up != null && sup != null) {
                    if (qty <= 0) { errors.add("Row " + (i + 1) + ": quantity must be > 0"); continue; }
                    if (up.signum() < 0) { errors.add("Row " + (i + 1) + ": unit price cannot be negative"); continue; }

                    total = total.add(up.multiply(BigDecimal.valueOf(qty)));
                    valid++;
                }
            }

            if (!errors.isEmpty()) {
                model.addAttribute("error", String.join("; ", errors));
                return prepareCreateView(model, invoice, ingredientIds, quantities, unitPrices, supplierIds);
            }
            if (valid == 0) {
                model.addAttribute("error", "Please add valid order details.");
                return prepareCreateView(model, invoice, ingredientIds, quantities, unitPrices, supplierIds);
            }

            // --- success path ---
            invoice.setTotalAmount(total);
            Integer invoiceId = purchaseInvoiceRepository.savePurchaseInvoice(invoice);

            for (int i = 0; i < ingredientIds.size(); i++) {
                Integer ing = ingredientIds.get(i);
                Integer qty = quantities.get(i);
                BigDecimal up = unitPrices.get(i);
                Integer sup = supplierIds.get(i);

                if (ing != null && qty != null && up != null && sup != null && qty > 0 && up.signum() >= 0) {
                    PurchaseOrderDetailBean d = new PurchaseOrderDetailBean();
                    d.setIngredientId(ing);
                    d.setQuantity(qty);
                    d.setUnitPrice(up);
                    d.setSupplierId(sup);
                    d.setPurchaseInvoiceId(invoiceId);

                    purchaseOrderDetailRepository.savePurchaseOrderDetail(d);
                    ingredientRepository.addStockQuantity(ing, qty);
                }
            }

            redirect.addFlashAttribute("success", "Purchase invoice '" + invoiceNo + "' created successfully.");
            return "redirect:/purchase/invoice-list";

        } catch (Exception e) {
            model.addAttribute("error", "Error creating purchase invoice: " + e.getMessage());
            return prepareCreateView(model, invoice, ingredientIds, quantities, unitPrices, supplierIds);
        }
    }

    // Helper to keep user data and render create view again
    private String prepareCreateView(
            Model model,
            PurchaseInvoiceBean invoice,
            List<Integer> ingredientIds,
            List<Integer> quantities,
            List<BigDecimal> unitPrices,
            List<Integer> supplierIds) {

        // pack posted rows -> JS will rebuild table
        List<Map<String, Object>> postedDetails = new ArrayList<>();
        if (ingredientIds != null) {
            for (int i = 0; i < ingredientIds.size(); i++) {
                java.util.Map<String, Object> row = new java.util.HashMap<>();
                row.put("ingredientId", ingredientIds.get(i));
                row.put("quantity",     (quantities  != null && i < quantities.size())  ? quantities.get(i)  : null);
                row.put("unitPrice",    (unitPrices  != null && i < unitPrices.size())  ? unitPrices.get(i)  : null);
                row.put("supplierId",   (supplierIds != null && i < supplierIds.size()) ? supplierIds.get(i) : null);
                postedDetails.add(row);
            }
        }

        model.addAttribute("invoice", invoice); // th:field retains values
        model.addAttribute("postedDetails", postedDetails);
        model.addAttribute("ingredients", ingredientRepository.findAllWithStock());
        model.addAttribute("suppliers",   supplierRepository.findAll());
        return "purchase/invoice-create";
    }

    // ---------- Update ----------
    @PostMapping("/invoice-update/{id}")
    public String updatePurchaseInvoice(
            @PathVariable Integer id,
            @ModelAttribute("invoice") PurchaseInvoiceBean invoice,
            @RequestParam(value = "ingredientIds", required = false) List<Integer> ingredientIds,
            @RequestParam(value = "quantities",   required = false) List<Integer> quantities,
            @RequestParam(value = "unitPrices",   required = false) List<BigDecimal> unitPrices,
            @RequestParam(value = "supplierIds",  required = false) List<Integer> supplierIds,
            RedirectAttributes redirect,
            Model model) {

        try {
            invoice.setId(id);

            if (invoice.getInvoiceNo() == null || invoice.getInvoiceNo().trim().isEmpty()) {
                redirect.addFlashAttribute("error", "Invoice number is required.");
                return "redirect:/purchase/invoice-edit/" + id;
            }
            final String invoiceNo = invoice.getInvoiceNo().trim();
            invoice.setInvoiceNo(invoiceNo);

            if (purchaseInvoiceRepository.invoiceNumberExistsForUpdate(invoiceNo, id)) {
                redirect.addFlashAttribute("error", "Invoice number '" + invoiceNo + "' already exists.");
                return "redirect:/purchase/invoice-edit/" + id;
            }

            // reverse old stock
            List<PurchaseOrderDetailBean> old = purchaseOrderDetailRepository.getByInvoiceId(id);
            for (PurchaseOrderDetailBean d : old) {
                ingredientRepository.subtractStockQuantity(d.getIngredientId(), d.getQuantity());
            }

            if (ingredientIds == null || ingredientIds.isEmpty()
                    || ingredientIds.stream().allMatch(v -> v == null)) {
                redirect.addFlashAttribute("error", "Please add at least one order detail item.");
                return "redirect:/purchase/invoice-edit/" + id;
            }

            BigDecimal total = BigDecimal.ZERO;
            int valid = 0;
            List<String> errors = new ArrayList<>();

            for (int i = 0; i < ingredientIds.size(); i++) {
                Integer ing = ingredientIds.get(i);
                Integer qty = quantities.get(i);
                BigDecimal up = unitPrices.get(i);
                Integer sup = supplierIds.get(i);

                if (ing != null && qty != null && up != null && sup != null) {
                    if (qty <= 0) { errors.add("Row " + (i+1) + ": quantity must be > 0"); continue; }
                    if (up.signum() < 0) { errors.add("Row " + (i+1) + ": unit price cannot be negative"); continue; }
                    total = total.add(up.multiply(BigDecimal.valueOf(qty)));
                    valid++;
                }
            }

            if (!errors.isEmpty()) {
                redirect.addFlashAttribute("error", String.join("; ", errors));
                return "redirect:/purchase/invoice-edit/" + id;
            }
            if (valid == 0) {
                redirect.addFlashAttribute("error", "Please add valid order details.");
                return "redirect:/purchase/invoice-edit/" + id;
            }

            invoice.setTotalAmount(total);
            purchaseInvoiceRepository.updatePurchaseInvoice(invoice);

            // delete old lines
            for (PurchaseOrderDetailBean d : old) {
                purchaseOrderDetailRepository.deletePurchaseOrderDetail(d.getId());
            }

            // insert new + re-add stock
            for (int i = 0; i < ingredientIds.size(); i++) {
                Integer ing = ingredientIds.get(i);
                Integer qty = quantities.get(i);
                BigDecimal up = unitPrices.get(i);
                Integer sup = supplierIds.get(i);
                if (ing != null && qty != null && up != null && sup != null && qty > 0 && up.signum() >= 0) {
                    PurchaseOrderDetailBean d = new PurchaseOrderDetailBean();
                    d.setIngredientId(ing);
                    d.setQuantity(qty);
                    d.setUnitPrice(up);
                    d.setSupplierId(sup);
                    d.setPurchaseInvoiceId(id);

                    purchaseOrderDetailRepository.savePurchaseOrderDetail(d);
                    ingredientRepository.addStockQuantity(ing, qty);
                }
            }

            redirect.addFlashAttribute("success", "Purchase invoice '" + invoiceNo + "' updated successfully.");
            return "redirect:/purchase/invoice-list";

        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Error updating purchase invoice: " + e.getMessage());
            return "redirect:/purchase/invoice-edit/" + id;
        }
    }

    // ---------- Delete ----------
    @PostMapping("/invoice-delete/{id}")
    public String deletePurchaseInvoice(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            PurchaseInvoiceBean invoice = purchaseInvoiceRepository.getById(id);
            String invoiceNumber = invoice != null ? invoice.getInvoiceNo() : "Unknown";

            List<PurchaseOrderDetailBean> lines = purchaseOrderDetailRepository.getByInvoiceId(id);
            for (PurchaseOrderDetailBean d : lines) {
                ingredientRepository.subtractStockQuantity(d.getIngredientId(), d.getQuantity());
                purchaseOrderDetailRepository.deletePurchaseOrderDetail(d.getId());
            }

            int rows = purchaseInvoiceRepository.deletePurchaseInvoice(id);
            if (rows > 0) {
                redirect.addFlashAttribute("success",
                        "Purchase invoice '" + invoiceNumber + "' deleted successfully.");
            } else {
                redirect.addFlashAttribute("error", "Invoice not found or could not be deleted.");
            }
        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Error deleting purchase invoice: " + e.getMessage());
        }
        return "redirect:/purchase/invoice-list";
    }
}
