package com.riskgate.model;

/** One reason that contributed to a payment's risk score. */
public record RiskFactor(String description, int points) {
}