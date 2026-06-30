package com.midterm.tranngocbaovy_k234111461_k234112e.models;

public class TopProduct {
    private String productName;
    private double oldPrice;
    private double newPrice;
    private double amountSaved;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getOldPrice() { return oldPrice; }
    public void setOldPrice(double oldPrice) { this.oldPrice = oldPrice; }

    public double getNewPrice() { return newPrice; }
    public void setNewPrice(double newPrice) { this.newPrice = newPrice; }

    public double getAmountSaved() { return amountSaved; }
    public void setAmountSaved(double amountSaved) { this.amountSaved = amountSaved; }
}
