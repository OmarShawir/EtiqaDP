package com.etiqa.dp.reinvest.controller;

/** Form data of PG-70 (renew a policy or buy a product). */
public class ReinvestForm {

    private String choice = "RENEW";
    private Long policyId;
    private Long productId;
    private Long editId;

    public String getChoice() { return choice; }
    public void setChoice(String choice) { this.choice = choice; }
    public Long getPolicyId() { return policyId; }
    public void setPolicyId(Long policyId) { this.policyId = policyId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getEditId() { return editId; }
    public void setEditId(Long editId) { this.editId = editId; }
}
