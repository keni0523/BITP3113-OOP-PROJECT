package controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Appliance;
import model.MonthlyReading;

/**
 * Member 3: Calculations, Savings & Monthly History.
 * Only active appliances are counted (is_deleted = 0).
 */
public class EstimatorController {

    // ---------------- TNB domestic tariff (from 1 July 2025) ----------------
    public static final double ENERGY_RATE_LOW_SEN  = 27.03; // sen/kWh, usage <= 1500 kWh
    public static final double ENERGY_RATE_HIGH_SEN = 37.03; // sen/kWh, usage above 1500 kWh
    public static final double CAPACITY_RATE_SEN    = 4.55;  // sen/kWh, all units
    public static final double NETWORK_RATE_SEN     = 12.85; // sen/kWh, all units
    public static final double RETAIL_CHARGE_RM     = 10.00; // RM per month
    public static final double ENERGY_TIER_LIMIT_KWH = 1500;
    public static final double RETAIL_WAIVER_LIMIT_KWH = 600;

    /** false = only units above 1500 kWh use 37.03 sen; true = all units. */
    public static final boolean HIGH_RATE_APPLIES_TO_ALL_UNITS = false;

    public static final int DEFAULT_DAYS_PER_MONTH = 30;
    public static final double HOG_REDUCTION_HOURS = 1.5;
    public static final int HOG_COUNT = 3;

    public static class BillBreakdown {
        public final double totalKwh;
        public final double energyChargeRm;
        public final double capacityChargeRm;
        public final double networkChargeRm;
        public final double retailChargeRm;
        public final double totalRm;

        public BillBreakdown(double totalKwh, double energy, double capacity,
                             double network, double retail) {
            this.totalKwh = totalKwh;
            this.energyChargeRm = energy;
            this.capacityChargeRm = capacity;
            this.networkChargeRm = network;
            this.retailChargeRm = retail;
            this.totalRm = energy + capacity + network + retail;
        }
    }

    public static class HogResult {
        public final Appliance appliance;
        public final double monthlyKwh;
        public final double hoursCut;
        public final double kwhSaved;
        public final double rmSaved;

        public HogResult(Appliance appliance, double monthlyKwh, double hoursCut,
                         double kwhSaved, double rmSaved) {
            this.appliance = appliance;
            this.monthlyKwh = monthlyKwh;
            this.hoursCut = hoursCut;
            this.kwhSaved = kwhSaved;
            this.rmSaved = rmSaved;
        }
    }

    public double calculateMonthlyKwh(Appliance a, int days) {
        int qty = Math.max(1, a.getQuantity());
        return a.getWattage() * a.getDailyHours() * qty * days / 1000.0;
    }

    public double calculateTotalKwh(List<Appliance> appliances, int days) {
        double total = 0;
        for (Appliance a : appliances) {
            total += calculateMonthlyKwh(a, days);
        }
        return total;
    }

    public BillBreakdown calculateBill(double kwh) {
        if (kwh <= 0) {
            return new BillBreakdown(0, 0, 0, 0, 0);
        }
        double energySen;
        if (kwh <= ENERGY_TIER_LIMIT_KWH) {
            energySen = kwh * ENERGY_RATE_LOW_SEN;
        } else if (HIGH_RATE_APPLIES_TO_ALL_UNITS) {
            energySen = kwh * ENERGY_RATE_HIGH_SEN;
        } else {
            energySen = ENERGY_TIER_LIMIT_KWH * ENERGY_RATE_LOW_SEN
                      + (kwh - ENERGY_TIER_LIMIT_KWH) * ENERGY_RATE_HIGH_SEN;
        }
        double energyRm   = energySen / 100.0;
        double capacityRm = kwh * CAPACITY_RATE_SEN / 100.0;
        double networkRm  = kwh * NETWORK_RATE_SEN / 100.0;
        double retailRm   = (kwh > RETAIL_WAIVER_LIMIT_KWH) ? RETAIL_CHARGE_RM : 0.0;
        return new BillBreakdown(kwh, energyRm, capacityRm, networkRm, retailRm);
    }

    public double calculateBillRm(double kwh) {
        return calculateBill(kwh).totalRm;
    }

    /** Energy Hog: top 3 appliances by kWh, savings if each runs 1.5 h/day less. */
    public List<HogResult> findEnergyHogs(List<Appliance> appliances, int days) {
        double totalKwh = calculateTotalKwh(appliances, days);
        double billNow = calculateBillRm(totalKwh);

        List<Appliance> sorted = new ArrayList<>(appliances);
        sorted.sort(Comparator.comparingDouble((Appliance a) -> calculateMonthlyKwh(a, days)).reversed());

        List<HogResult> hogs = new ArrayList<>();
        for (int i = 0; i < sorted.size() && i < HOG_COUNT; i++) {
            Appliance a = sorted.get(i);
            double monthlyKwh = calculateMonthlyKwh(a, days);
            double hoursCut = Math.min(HOG_REDUCTION_HOURS, a.getDailyHours());
            int qty = Math.max(1, a.getQuantity());
            double kwhSaved = a.getWattage() * hoursCut * qty * days / 1000.0;
            double rmSaved = billNow - calculateBillRm(totalKwh - kwhSaved);
            hogs.add(new HogResult(a, monthlyKwh, hoursCut, kwhSaved, rmSaved));
        }
        return hogs;
    }

    public double calculateTotalPotentialSavings(List<Appliance> appliances, int days) {
        double totalKwh = calculateTotalKwh(appliances, days);
        double kwhSaved = 0;
        for (HogResult h : findEnergyHogs(appliances, days)) {
            kwhSaved += h.kwhSaved;
        }
        return calculateBillRm(totalKwh) - calculateBillRm(totalKwh - kwhSaved);
    }

    public Map<String, Double> getCostPerAppliance(List<Appliance> appliances, int days) {
        Map<String, Double> result = new LinkedHashMap<>();
        double totalKwh = calculateTotalKwh(appliances, days);
        double totalBill = calculateBillRm(totalKwh);
        for (Appliance a : appliances) {
            double share = totalKwh > 0 ? calculateMonthlyKwh(a, days) / totalKwh : 0;
            String label = a.getApplianceName() + " (" + a.getApplianceId() + ")";
            result.put(label, round2(totalBill * share));
        }
        return result;
    }

    public Map<String, Double> getKwhByRoom(List<Appliance> appliances, int days) {
        Map<String, Double> result = new LinkedHashMap<>();
        for (Appliance a : appliances) {
            String room = a.getRoomName() != null ? a.getRoomName() : a.getRoomId();
            result.merge(room, calculateMonthlyKwh(a, days), Double::sum);
        }
        return result;
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public List<Appliance> getActiveAppliances(String userId) {
        List<Appliance> list = new ArrayList<>();
        String sql = "SELECT a.*, r.room_name FROM appliances a "
                   + "LEFT JOIN rooms r ON a.room_id = r.room_id "
                   + "WHERE a.user_id = ? AND a.is_deleted = 0 "
                   + "ORDER BY a.appliance_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Appliance a = new Appliance(
                        rs.getString("appliance_id"),
                        rs.getString("user_id"),
                        rs.getString("room_id"),
                        rs.getString("appliance_name"),
                        rs.getDouble("wattage"),
                        rs.getDouble("daily_hours"),
                        rs.getInt("quantity"),
                        rs.getInt("is_deleted")
                    );
                    a.setRoomName(rs.getString("room_name"));
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public MonthlyReading buildCurrentReading(String userId, String billingMonth, int days) {
        List<Appliance> appliances = getActiveAppliances(userId);
        double kwh = calculateTotalKwh(appliances, days);
        double cost = calculateBillRm(kwh);
        double savings = calculateTotalPotentialSavings(appliances, days);
        return new MonthlyReading(null, userId, billingMonth,
                                  round2(kwh), round2(cost), round2(savings));
    }

    public boolean saveMonthlyReading(MonthlyReading reading) {
        String existingId = findReadingId(reading.getUserId(), reading.getBillingMonth());
        if (existingId != null) {
            String sql = "UPDATE monthly_readings SET total_kwh = ?, estimated_cost_rm = ?, "
                       + "potential_savings_rm = ? WHERE reading_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDouble(1, reading.getTotalKwh());
                pstmt.setDouble(2, reading.getEstimatedCostRm());
                pstmt.setDouble(3, reading.getPotentialSavingsRm());
                pstmt.setString(4, existingId);
                reading.setReadingId(existingId);
                return pstmt.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }
        String newId = DBConnection.generateNextId("monthly_readings", "reading_id", "M");
        String sql = "INSERT INTO monthly_readings (reading_id, user_id, billing_month, "
                   + "total_kwh, estimated_cost_rm, potential_savings_rm) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newId);
            pstmt.setString(2, reading.getUserId());
            pstmt.setString(3, reading.getBillingMonth());
            pstmt.setDouble(4, reading.getTotalKwh());
            pstmt.setDouble(5, reading.getEstimatedCostRm());
            pstmt.setDouble(6, reading.getPotentialSavingsRm());
            reading.setReadingId(newId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean readingExists(String userId, String billingMonth) {
        return findReadingId(userId, billingMonth) != null;
    }

    private String findReadingId(String userId, String billingMonth) {
        String sql = "SELECT reading_id FROM monthly_readings WHERE user_id = ? AND billing_month = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setString(2, billingMonth);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("reading_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<MonthlyReading> getMonthlyHistory(String userId) {
        List<MonthlyReading> list = new ArrayList<>();
        String sql = "SELECT * FROM monthly_readings WHERE user_id = ? ORDER BY billing_month ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new MonthlyReading(
                        rs.getString("reading_id"),
                        rs.getString("user_id"),
                        rs.getString("billing_month"),
                        rs.getDouble("total_kwh"),
                        rs.getDouble("estimated_cost_rm"),
                        rs.getDouble("potential_savings_rm")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
