package com.riskgate.service;

import com.riskgate.model.Merchant;
import com.riskgate.model.Payment;
import com.riskgate.model.PaymentStatus;
import com.riskgate.model.RiskCategory;
import com.riskgate.model.RiskFactor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Shared business logic for both the web UI and the REST API.
 * In-memory sample data for now; will be replaced by a Spring Data repository.
 */
@Service
public class PaymentService {

    private final RiskEngine riskEngine;

    private final Map<Long, Merchant> merchants = Map.of(
            1L, new Merchant(1L, "NordBet", "Gaming", RiskCategory.HIGH),
            2L, new Merchant(2L, "CryptoSwap", "Crypto", RiskCategory.HIGH),
            3L, new Merchant(3L, "NordicTravel", "Travel", RiskCategory.MEDIUM),
            4L, new Merchant(4L, "BookCorner", "Retail", RiskCategory.LOW)
    );

    private final List<Payment> payments = new ArrayList<>();

    public PaymentService(RiskEngine riskEngine) {
        this.riskEngine = riskEngine;
        add(new Payment(1L, 4L, new BigDecimal("249.00"), "SEK", "tok_a1b2c3", "4242", "SE"));
        add(new Payment(2L, 3L, new BigDecimal("8900.00"), "SEK", "tok_d4e5f6", "1881", "NO"));
        add(new Payment(3L, 1L, new BigDecimal("15000.00"), "SEK", "tok_g7h8i9", "0005", "SE"));
        add(new Payment(4L, 2L, new BigDecimal("25000.00"), "EUR", "tok_j1k2l3", "9424", "US"));
        add(new Payment(5L, 1L, new BigDecimal("500.00"), "SEK", "tok_m4n5o6", "3220", "SE"));
    }

    private void add(Payment payment) {
        Merchant merchant = merchants.get(payment.getMerchantId());
        int score = riskEngine.score(payment, merchant);
        payment.setRiskScore(score);
        payment.setStatus(riskEngine.decide(score));
        payments.add(payment);
    }

    public List<Payment> findAll() {
        return List.copyOf(payments);
    }

    public Optional<Payment> findById(Long id) {
        return payments.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
    }

    public Optional<Merchant> findMerchant(Long id) {
        return Optional.ofNullable(merchants.get(id));
    }

    public Map<Long, Merchant> findAllMerchants() {
        return merchants;
    }

    /*
     Number of payments per status, e.g. {"APPROVED": 2, "REVIEW": 2, ...}.
     */
    public Map<String, Long> statusSummary() {
        Map<String, Long> summary = new LinkedHashMap<>();
        for (PaymentStatus status : PaymentStatus.values()) {
            long count = payments.stream()
                    .filter(p -> p.getStatus() == status)
                    .count();
            summary.put(status.name(), count);
        }
        return summary;
    }

    public List<RiskFactor> riskFactorsFor(Payment payment) {
        Merchant merchant = merchants.get(payment.getMerchantId());
        return riskEngine.explain(payment, merchant);
    }
}