package model;

public class MonthlyReading {
    private String readingId;
    private String userId;
    private String billingMonth;
    private double totalKwh;
    private double estimatedCostRm;
    private double potentialSavingsRm;

    public MonthlyReading() {}

    public MonthlyReading(String readingId, String userId, String billingMonth,
                          double totalKwh, double estimatedCostRm, double potentialSavingsRm) {
        this.readingId = readingId;
        this.userId = userId;
        this.billingMonth = billingMonth;
        this.totalKwh = totalKwh;
        this.estimatedCostRm = estimatedCostRm;
        this.potentialSavingsRm = potentialSavingsRm;
    }

    public String getReadingId() { return readingId; }
    public void setReadingId(String readingId) { this.readingId = readingId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getBillingMonth() { return billingMonth; }
    public void setBillingMonth(String billingMonth) { this.billingMonth = billingMonth; }

    public double getTotalKwh() { return totalKwh; }
    public void setTotalKwh(double totalKwh) { this.totalKwh = totalKwh; }

    public double getEstimatedCostRm() { return estimatedCostRm; }
    public void setEstimatedCostRm(double estimatedCostRm) { this.estimatedCostRm = estimatedCostRm; }

    public double getPotentialSavingsRm() { return potentialSavingsRm; }
    public void setPotentialSavingsRm(double potentialSavingsRm) { this.potentialSavingsRm = potentialSavingsRm; }
}