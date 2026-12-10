package com.riskgate.service;

import com.riskgate.form.PaymentForm;
import com.riskgate.model.Merchant;
import com.riskgate.model.Payment;
import com.riskgate.model.PaymentStatus;
import com.riskgate.model.RiskCategory;
import com.riskgate.model.RiskFactor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Shared business logic for both the web UI and the REST API.
 * In-memory storage for now; the map will be replaced by a Spring Data repository.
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

    // Thread-safe: several HTTP requests can hit the service at the same time
    private final Map<Long, Payment> payments = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public PaymentService(RiskEngine riskEngine) {
        this.riskEngine = riskEngine;
        seed(4L, "249.00", "SEK", "4242", "SE");
        seed(3L, "8900.00", "SEK", "1881", "NO");
        seed(1L, "15000.00", "SEK", "0005", "SE");
        seed(2L, "25000.00", "EUR", "9424", "US");
        seed(1L, "500.00", "SEK", "3220", "SE");
    }

    // ---------- Queries ----------

    public List<Payment> findAll() {
        return payments.values().stream()
                .sorted(Comparator.comparing(Payment::getId))
                .toList();
    }

    public Optional<Payment> findById(Long id) {
        return Optional.ofNullable(payments.get(id));
    }

    public Optional<Merchant> findMerchant(Long id) {
        return Optional.ofNullable(merchants.get(id));
    }

    public Map<Long, Merchant> findAllMerchants() {
        return merchants;
    }

    public List<Merchant> merchantOptions() {
        return merchants.values().stream()
                .sorted(Comparator.comparing(Merchant::getId))
                .toList();
    }

    /** Number of payments per status, e.g. {"APPROVED": 3, "REVIEW": 1, ...}. */
    public Map<String, Long> statusSummary() {
        Map<String, Long> summary = new LinkedHashMap<>();
        for (PaymentStatus status : PaymentStatus.values()) {
            long count = payments.values().stream()
                    .filter(p -> p.getStatus() == status)
                    .count();
            summary.put(status.name(), count);
        }
        return summary;
    }

    public List<RiskFactor> riskFactorsFor(Payment payment) {
        return riskEngine.explain(payment, merchants.get(payment.getMerchantId()));
    }

    // ---------- Commands ----------

    public Payment create(PaymentForm form) {
        Payment payment = new Payment();
        payment.setId(nextId.getAndIncrement());
        payment.setCardToken(generateToken());
        payment.setCreatedAt(Instant.now());
        applyForm(payment, form);
        assess(payment);
        payments.put(payment.getId(), payment);
        return payment;
    }

    /** Updates an existing payment (same id) and re-runs the risk assessment. */
    public Payment update(Long id, PaymentForm form) {
        Payment payment = findById(id)
                .orElseThrow(() -> new NoSuchElementException("Payment " + id + " not found"));
        if (!isEditable(payment)) {
            throw new IllegalStateException("Payment " + id + " is " + payment.getStatus() + " and cannot be edited");
        }
        applyForm(payment, form);
        assess(payment);
        return payment;
    }

    /** Business rule: only payments awaiting a decision may be changed. */
    public boolean isEditable(Payment payment) {
        return payment.getStatus() == PaymentStatus.REVIEW
                || payment.getStatus() == PaymentStatus.PENDING;
    }

    // ---------- Helpers ----------

    private void applyForm(Payment payment, PaymentForm form) {
        payment.setMerchantId(form.getMerchantId());
        payment.setAmount(form.getAmount());
        payment.setCurrency(form.getCurrency().toUpperCase());
        payment.setCardLast4(form.getCardLast4());
        payment.setCustomerCountry(form.getCustomerCountry().toUpperCase());
    }

    private void assess(Payment payment) {
        Merchant merchant = merchants.get(payment.getMerchantId());
        int score = riskEngine.score(payment, merchant);
        payment.setRiskScore(score);
        payment.setStatus(riskEngine.decide(score));
    }

    private String generateToken() {
        return "tok_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    private void seed(long merchantId, String amount, String currency, String last4, String country) {
        PaymentForm form = new PaymentForm();
        form.setMerchantId(merchantId);
        form.setAmount(new BigDecimal(amount));
        form.setCurrency(currency);
        form.setCardLast4(last4);
        form.setCustomerCountry(country);
        create(form);
    }
}