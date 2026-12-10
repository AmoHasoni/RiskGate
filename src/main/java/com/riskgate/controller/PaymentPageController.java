package com.riskgate.controller;

import com.riskgate.model.Payment;
import com.riskgate.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

/** Web UI: returns view names, rendered to HTML by Thymeleaf. */
@Controller
@RequestMapping("/payments")
public class PaymentPageController {

    private final PaymentService paymentService;

    public PaymentPageController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Payments");
        model.addAttribute("payments", paymentService.findAll());
        model.addAttribute("merchants", paymentService.findAllMerchants());
        model.addAttribute("stats", paymentService.statusSummary());
        return "payments/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Payment payment = paymentService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment " + id + " not found"));

        model.addAttribute("pageTitle", "Payment #" + id);
        model.addAttribute("payment", payment);
        model.addAttribute("merchant", paymentService.findMerchant(payment.getMerchantId()).orElse(null));
        model.addAttribute("riskFactors", paymentService.riskFactorsFor(payment));
        return "payments/detail";
    }
}