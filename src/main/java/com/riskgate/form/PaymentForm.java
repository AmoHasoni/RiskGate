package com.riskgate.form;

import com.riskgate.model.Payment;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

/*
 User input from the payment form. Kept separate from the Payment model:
 the service maps validated values onto a Payment.
 The card token is generated server-side - a full card number is never accepted.
 */
public class PaymentForm {

    @NotNull(message = "Choose a merchant.")
    private Long merchantId;

    @NotNull(message = "Enter an amount.")
    @DecimalMin(value = "0.01", message = "Amount must be at least 0.01.")
    @Digits(integer = 8, fraction = 2, message = "Max 8 digits and 2 decimals.")
    private BigDecimal amount;

    @NotBlank(message = "Choose a currency.")
    @Pattern(regexp = "SEK|EUR|USD|NOK", message = "Unsupported currency.")
    private String currency = "SEK";

    @NotBlank(message = "Enter the last four card digits.")
    @Pattern(regexp = "\\d{4}", message = "Enter exactly four digits.")
    private String cardLast4;

    @NotBlank(message = "Enter a country code.")
    @Pattern(regexp = "[A-Za-z]{2}", message = "Use a two-letter country code, e.g. SE.")
    private String customerCountry = "SE";

    // Pre-fills the form when editing an existing payment.
    public static PaymentForm from(Payment payment) {
        PaymentForm form = new PaymentForm();
        form.setMerchantId(payment.getMerchantId());
        form.setAmount(payment.getAmount());
        form.setCurrency(payment.getCurrency());
        form.setCardLast4(payment.getCardLast4());
        form.setCustomerCountry(payment.getCustomerCountry());
        return form;
    }

    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }
    public String getCustomerCountry() { return customerCountry; }
    public void setCustomerCountry(String customerCountry) { this.customerCountry = customerCountry; }
}