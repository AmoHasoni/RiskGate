package com.riskgate.service;

import com.riskgate.model.Merchant;
import com.riskgate.model.Payment;
import com.riskgate.model.PaymentStatus;
import com.riskgate.model.RiskCategory;
import com.riskgate.model.RiskFactor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Rule-based risk assessment. Business logic belongs here, not in the controller. */
@Service
public class RiskEngine {

    private static final BigDecimal LARGE_AMOUNT = new BigDecimal("10000");
    private static final String HOME_COUNTRY = "SE";

    /** Returns every rule that matched, so the score can be explained. */
    public List<RiskFactor> explain(Payment payment, Merchant merchant) {
        List<RiskFactor> factors = new ArrayList<>();

        if (merchant.getRiskCategory() == RiskCategory.HIGH) {
            factors.add(new RiskFactor("Merchant in HIGH risk category", 30));
        } else if (merchant.getRiskCategory() == RiskCategory.MEDIUM) {
            factors.add(new RiskFactor("Merchant in MEDIUM risk category", 15));
        }

        if (payment.getAmount().compareTo(LARGE_AMOUNT) > 0) {
            factors.add(new RiskFactor("Amount above 10,000", 25));
        }

        if (!HOME_COUNTRY.equalsIgnoreCase(payment.getCustomerCountry())) {
            factors.add(new RiskFactor("Customer outside Sweden", 15));
        }

        return factors;
    }

    public int score(Payment payment, Merchant merchant) {
        int total = explain(payment, merchant).stream()
                .mapToInt(RiskFactor::points)
                .sum();
        return Math.min(total, 100);
    }

    public PaymentStatus decide(int score) {
        if (score >= 70) return PaymentStatus.DECLINED;
        if (score >= 40) return PaymentStatus.REVIEW;
        return PaymentStatus.APPROVED;
    }
}