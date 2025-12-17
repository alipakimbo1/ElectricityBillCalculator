package com.example.electricitybillcalculator;

public class Bill {
    private int id;
    private String month;
    private double unitsUsed;
    private double rebatePercentage;
    private double totalCharges;
    private double finalCost;

    // Constructor
    public Bill() {}

    public Bill(String month, double unitsUsed, double rebatePercentage,
                double totalCharges, double finalCost) {
        this.month = month;
        this.unitsUsed = unitsUsed;
        this.rebatePercentage = rebatePercentage;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public double getUnitsUsed() { return unitsUsed; }
    public void setUnitsUsed(double unitsUsed) { this.unitsUsed = unitsUsed; }

    public double getRebatePercentage() { return rebatePercentage; }
    public void setRebatePercentage(double rebatePercentage) { this.rebatePercentage = rebatePercentage; }

    public double getTotalCharges() { return totalCharges; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }

    public double getFinalCost() { return finalCost; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}