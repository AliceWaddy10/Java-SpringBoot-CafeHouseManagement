package com.SpringBoost.cafe_house.Controller;

import com.SpringBoost.cafe_house.Model.PurchaseOrderDetailBean;
import com.SpringBoost.cafe_house.Repository.PurchaseOrderDetailRepository;
import com.SpringBoost.cafe_house.Repository.PurchaseInvoiceRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/purchase-order-details")
public class PurchaseOrderDetailController {

    @Autowired
    private PurchaseOrderDetailRepository detailRepo;

    @Autowired
    private PurchaseInvoiceRepository invoiceRepo;

    @GetMapping("/list")
    public String listAll(Model model) {
        List<Map<String, Object>> details = detailRepo.getPurchaseOrderDetailsWithNames();
        model.addAttribute("details", details);
        return "purchase-order-detail/list";
    }

    @GetMapping("/purchase-invoices/{invoiceId}/details")
    public String listByInvoice(@PathVariable Integer invoiceId, Model model) {
        var invoice = invoiceRepo.getById(invoiceId);
        var lines = detailRepo.getByInvoiceId(invoiceId);
        model.addAttribute("invoice", invoice);
        model.addAttribute("details", lines);
        return "purchase-order-detail/list";
    }

    @GetMapping("/purchase-order-details/new")
    public String createForm(@RequestParam(required = false) Integer invoiceId, Model model) {
        PurchaseOrderDetailBean form = new PurchaseOrderDetailBean();
        form.setPurchaseInvoiceId(invoiceId);
        model.addAttribute("detail", form);
        model.addAttribute("formTitle", "Add Line Item");
        model.addAttribute("submitLabel", "Save");
        return "purchase-order-detail/form";
    }

    @GetMapping("/purchase-invoices/{invoiceId}/details/new")
    public String createFormUnderInvoice(@PathVariable Integer invoiceId, Model model) {
        return createForm(invoiceId, model);
    }

    @PostMapping("/purchase-order-details")
    public String create(@ModelAttribute("detail") PurchaseOrderDetailBean detail,
                         BindingResult result,
                         RedirectAttributes ra) {
        if (result.hasErrors()) return "purchase-order-detail/form";
        detailRepo.savePurchaseOrderDetail(detail);
        ra.addFlashAttribute("msg", "Line item added.");
        if (detail.getPurchaseInvoiceId() != null) {
            return "redirect:/purchase-invoices/" + detail.getPurchaseInvoiceId();
        }
        return "redirect:/purchase-order-details";
    }

    @GetMapping("/purchase-order-details/{id}")
    public String details(@PathVariable Integer id, Model model) {
        var bean = detailRepo.getById(id);
        model.addAttribute("detail", bean);
        return "purchase-order-detail/details";
    }

    @GetMapping("/purchase-order-details/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        var bean = detailRepo.getById(id);
        model.addAttribute("detail", bean);
        model.addAttribute("formTitle", "Edit Line Item");
        model.addAttribute("submitLabel", "Update");
        return "purchase-order-detail/form";
    }

    @PostMapping("/purchase-order-details/{id}")
    public String update(@PathVariable Integer id,
                         @ModelAttribute("detail") PurchaseOrderDetailBean detail,
                         BindingResult result,
                         RedirectAttributes ra) {
        if (result.hasErrors()) return "purchase-order-detail/form";
        detail.setId(id);
        detailRepo.updatePurchaseOrderDetail(detail);
        ra.addFlashAttribute("msg", "Line item updated.");
        if (detail.getPurchaseInvoiceId() != null) {
            return "redirect:/purchase-invoices/" + detail.getPurchaseInvoiceId();
        }
        return "redirect:/purchase-order-details";
    }

    @PostMapping("/purchase-order-details/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        Integer invoiceId = null;
        try { invoiceId = detailRepo.getById(id).getPurchaseInvoiceId(); } catch (Exception ignored) {}
        detailRepo.deletePurchaseOrderDetail(id);
        ra.addFlashAttribute("msg", "Line item deleted.");
        if (invoiceId != null) return "redirect:/purchase-invoices/" + invoiceId;
        return "redirect:/purchase-order-details";
    }
}
