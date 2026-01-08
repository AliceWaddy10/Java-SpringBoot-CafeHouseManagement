package com.SpringBoost.cafe_house.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.SpringBoost.cafe_house.Model.PaymentBean;
import com.SpringBoost.cafe_house.Repository.PaymentRepository;

@Controller
@RequestMapping("/payment")
public class PaymentPageController {

    @Autowired
    private PaymentRepository paymentRepository;

    @GetMapping("/list")
    public String list(Model model) {
        List<PaymentBean> payments = paymentRepository.getAllPaymentsWithMethodName();
        model.addAttribute("payments", payments);
        return "payments/list"; // templates/payments/list.html
    }
}
