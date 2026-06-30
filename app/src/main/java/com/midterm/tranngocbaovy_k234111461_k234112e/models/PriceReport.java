package com.midterm.tranngocbaovy_k234111461_k234112e.models;

public class PriceReport {
    private String categoryName;
    private double averagePrice;
    private double lowestPrice;
    private double highestPrice;

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public double getAveragePrice() { return averagePrice; }
    public void setAveragePrice(double averagePrice) { this.averagePrice = averagePrice; }

    public double getLowestPrice() { return lowestPrice; }
    public void setLowestPrice(double lowestPrice) { this.lowestPrice = lowestPrice; }

    public double getHighestPrice() { return highestPrice; }
    public void setHighestPrice(double highestPrice) { this.highestPrice = highestPrice; }
}
