package com.riskgate.model;

public class Merchant {
    private Long id;
    private String name;
    private String industry;          // e.g. "Gaming", "Crypto", "Travel"
    private RiskCategory riskCategory;

    public Merchant() {}

    public Merchant(Long id, String name, String industry, RiskCategory riskCategory) {
        this.id = id;
        this.name = name;
        this.industry = industry;
        this.riskCategory = riskCategory;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public RiskCategory getRiskCategory() { return riskCategory; }
    public void setRiskCategory(RiskCategory riskCategory) { this.riskCategory = riskCategory; }
}