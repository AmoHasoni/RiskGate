package com.riskgate.model;

import java.math.BigDecimal;
import java.time.Instant;

/*
 * A simulated payment. Real card numbers are NEVER stored -
 * only a fake token and the last four digits.
 */
public class Payment {
    private Long id;
    private Long merchantId;
    private BigDecimal amount;        // BigDecimal, never double, for money
    private String currency;          // "SEK", "EUR"
    private String cardToken;         // "tok_..."
    private String cardLast4;         // "4242"
    private String customerCountry;   // ISO country code, e.g. "SE"
    private int riskScore;            // 0-100
    private PaymentStatus status = PaymentStatus.PENDING;
    private Instant createdAt = Instant.now();

    public Payment() {}

    public Payment(Long id, Long merchantId, BigDecimal amount, String currency,
                   String cardToken, String cardLast4, String customerCountry) {
        this.id = id;
        this.merchantId = merchantId;
        this.amount = amount;
        this.currency = currency;
        this.cardToken = cardToken;
        this.cardLast4 = cardLast4;
        this.customerCountry = customerCountry;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getCardToken() { return cardToken; }
    public void setCardToken(String cardToken) { this.cardToken = cardToken; }
    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
    public String getCustomerCountry() { return customerCountry; }
    public void setCustomerCountry(String customerCountry) { this.customerCountry = customerCountry; }
    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}