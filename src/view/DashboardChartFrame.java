package view;

import controller.EstimatorController;
import controller.EstimatorController.BillBreakdown;
import controller.EstimatorController.HogResult;
import model.Appliance;
import model.MonthlyReading;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * Member 3: Dashboard with cost calculator, Energy Hog simulator,
 * JFreeChart pie & bar charts, and monthly history.
 * Open after login: new DashboardChartFrame(user.getUserId()).setVisible(true);
 */
public class DashboardChartFrame extends JFrame {

    private static final Color TEAL = new Color(18, 82, 94);
    private static final Color GREEN = new Color(28, 130, 95);
    private static final Color ORANGE = new Color(214, 120, 40);
    private static final Color LIGHT_BG = new Color(244, 247, 248);
    private static final Color[] PIE_COLOURS = {
        TEAL, ORANGE, GREEN, new Color(70, 130, 180), new Color(150, 90, 160),
        new Color(200, 170, 50), new Color(120, 120, 130)
    };

    private final EstimatorController controller;
    private final String userId;

    private JSpinner spnDays;
    private JTextField txtMonth;

    private JLabel lblTotalKwh;
    private JLabel lblTotalBill;
    private JLabel lblSavings;
    private JLabel lblApplianceCount;

    private ChartPanel piePanel;
    private ChartPanel barPanel;
    private ChartPanel historyChartPanel;

    private DefaultTableModel calcTableModel;
    private DefaultTableModel billTableModel;
    private DefaultTableModel hogTableModel;
    private DefaultTableModel historyTableModel;
    private JLabel lblHogSummary;

    private final DecimalFormat df2 = new DecimalFormat("#,##0.00");

    public DashboardChartFrame(String userId) {
        this.userId = userId;
        this.controller = new EstimatorController();

        setTitle("Energy Dashboard - Cost Calculator, Savings & Charts");
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.add(createHeader(), BorderLayout.NORTH);
        top.add(createSummaryCards(), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("Charts", createChartsTab());
        tabs.addTab("Cost Calculator", createCalculatorTab());
        tabs.addTab("Energy Hog Simulator", createHogTab());
        tabs.addTab("Monthly History", createHistoryTab());
        add(tabs, BorderLayout.CENTER);

        refreshDashboard();
        refreshHistory();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(TEAL);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("⚡ Energy Dashboard  (User " + userId + ")");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        JLabel lblMonth = new JLabel("Billing month (YYYY-MM):");
        lblMonth.setForeground(Color.WHITE);
        txtMonth = new JTextField(YearMonth.now().toString(), 7);

        JLabel lblDays = new JLabel("Days:");
        lblDays.setForeground(Color.WHITE);
        spnDays = new JSpinner(new SpinnerNumberModel(EstimatorController.DEFAULT_DAYS_PER_MONTH, 1, 31, 1));
        spnDays.addChangeListener(e -> refreshDashboard());

        JButton btnRefresh = styleButton("Refresh", new Color(60, 120, 135));
        btnRefresh.addActionListener(e -> {
            refreshDashboard();
            refreshHistory();
        });

        JButton btnSave = styleButton("Save This Month", GREEN);
        btnSave.addActionListener(e -> saveCurrentMonth());

        controls.add(lblMonth);
        controls.add(txtMonth);
        controls.add(lblDays);
        controls.add(spnDays);
        controls.add(btnRefresh);
        controls.add(btnSave);
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    private JPanel createSummaryCards() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setBackground(LIGHT_BG);
        cards.setBorder(new EmptyBorder(12, 18, 12, 18));

        lblTotalKwh = new JLabel("-");
        lblTotalBill = new JLabel("-");
        lblSavings = new JLabel("-");
        lblApplianceCount = new JLabel("-");

        cards.add(createCard("Monthly Usage", lblTotalKwh, TEAL));
        cards.add(createCard("Estimated TNB Bill", lblTotalBill, ORANGE));
        cards.add(createCard("Potential Savings (Top 3 Hogs)", lblSavings, GREEN));
        cards.add(createCard("Active Appliances", lblApplianceCount, new Color(90, 90, 110)));
        return cards;
    }

    private JPanel createCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
            new EmptyBorder(8, 12, 8, 12)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitle.setForeground(Color.GRAY);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(accent);

        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(valueLabel);
        return card;
    }

    private JPanel createChartsTab() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        piePanel = new ChartPanel(null);
        barPanel = new ChartPanel(null);
        panel.add(piePanel);
        panel.add(barPanel);
        return panel;
    }

    private JPanel createCalculatorTab() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        calcTableModel = createReadOnlyModel(new String[] {
            "ID", "Appliance", "Room", "Watt (W)", "Hours/Day", "Qty", "Monthly kWh", "Cost Share (RM)"
        });
        JPanel top = new JPanel(new BorderLayout());
        top.add(createSectionLabel("Monthly kWh = Watt x Hours/Day x Qty x Days / 1000"), BorderLayout.NORTH);
        top.add(new JScrollPane(createTable(calcTableModel)), BorderLayout.CENTER);

        billTableModel = createReadOnlyModel(new String[] { "TNB Bill Component", "Rate", "Amount (RM)" });
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(createSectionLabel("TNB Domestic Tariff Breakdown (from 1 July 2025)"), BorderLayout.NORTH);
        bottom.add(new JScrollPane(createTable(billTableModel)), BorderLayout.CENTER);

        panel.add(top);
        panel.add(bottom);
        return panel;
    }

    private JPanel createHogTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        panel.add(createSectionLabel("\"Energy Hog\" Savings Simulator: your top 3 appliances by monthly kWh, "
            + "if each is used " + EstimatorController.HOG_REDUCTION_HOURS + " hours less per day"), BorderLayout.NORTH);

        hogTableModel = createReadOnlyModel(new String[] {
            "Rank", "Appliance", "Room", "Current kWh/Month", "Hours Cut/Day", "kWh Saved", "RM Saved/Month", "RM Saved/Year"
        });
        JTable table = createTable(hogTableModel);
        table.setRowHeight(30);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        lblHogSummary = new JLabel(" ");
        lblHogSummary.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblHogSummary.setForeground(GREEN);
        lblHogSummary.setBorder(new EmptyBorder(8, 4, 8, 4));
        panel.add(lblHogSummary, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createHistoryTab() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        historyTableModel = createReadOnlyModel(new String[] {
            "Reading ID", "Billing Month", "Total kWh", "Estimated Cost (RM)", "Potential Savings (RM)"
        });
        JPanel left = new JPanel(new BorderLayout());
        left.add(createSectionLabel("Saved monthly readings"), BorderLayout.NORTH);
        left.add(new JScrollPane(createTable(historyTableModel)), BorderLayout.CENTER);

        historyChartPanel = new ChartPanel(null);
        panel.add(left);
        panel.add(historyChartPanel);
        return panel;
    }

    private void refreshDashboard() {
        int days = (Integer) spnDays.getValue();
        List<Appliance> appliances = controller.getActiveAppliances(userId);

        double totalKwh = controller.calculateTotalKwh(appliances, days);
        BillBreakdown bill = controller.calculateBill(totalKwh);
        List<HogResult> hogs = controller.findEnergyHogs(appliances, days);
        double totalSavings = controller.calculateTotalPotentialSavings(appliances, days);

        lblTotalKwh.setText(df2.format(totalKwh) + " kWh");
        lblTotalBill.setText("RM " + df2.format(bill.totalRm));
        lblSavings.setText("RM " + df2.format(totalSavings) + " / month");
        lblApplianceCount.setText(String.valueOf(appliances.size()));

        updateCharts(appliances, days);
        updateCalculatorTables(appliances, days, bill);
        updateHogTable(hogs, totalSavings);
    }

    private void updateCharts(List<Appliance> appliances, int days) {
        DefaultPieDataset<String> pieData = new DefaultPieDataset<>();
        for (Map.Entry<String, Double> e : controller.getKwhByRoom(appliances, days).entrySet()) {
            pieData.setValue(e.getKey(), EstimatorController.round2(e.getValue()));
        }
        JFreeChart pie = ChartFactory.createPieChart("Monthly kWh by Room", pieData, true, true, false);
        @SuppressWarnings("unchecked")
        PiePlot<String> piePlot = (PiePlot<String>) pie.getPlot();
        piePlot.setLabelGenerator(new StandardPieSectionLabelGenerator(
            "{0}: {1} kWh ({2})", new DecimalFormat("0.0"), new DecimalFormat("0.0%")));
        piePlot.setNoDataMessage("No active appliances yet");
        piePlot.setBackgroundPaint(Color.WHITE);
        piePlot.setOutlineVisible(false);
        int i = 0;
        for (String key : pieData.getKeys()) {
            piePlot.setSectionPaint(key, PIE_COLOURS[i++ % PIE_COLOURS.length]);
        }
        piePanel.setChart(pie);

        DefaultCategoryDataset barData = new DefaultCategoryDataset();
        for (Map.Entry<String, Double> e : controller.getCostPerAppliance(appliances, days).entrySet()) {
            barData.addValue(e.getValue(), "Cost (RM)", e.getKey());
        }
        JFreeChart bar = ChartFactory.createBarChart("Monthly Cost per Appliance", "Appliance", "RM",
            barData, PlotOrientation.HORIZONTAL, false, true, false);
        CategoryPlot barPlot = bar.getCategoryPlot();
        barPlot.setBackgroundPaint(Color.WHITE);
        barPlot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        barPlot.setNoDataMessage("No active appliances yet");
        BarRenderer renderer = (BarRenderer) barPlot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, ORANGE);
        renderer.setShadowVisible(false);
        barPanel.setChart(bar);
    }

    private void updateCalculatorTables(List<Appliance> appliances, int days, BillBreakdown bill) {
        calcTableModel.setRowCount(0);
        Map<String, Double> costs = controller.getCostPerAppliance(appliances, days);
        for (Appliance a : appliances) {
            String key = a.getApplianceName() + " (" + a.getApplianceId() + ")";
            calcTableModel.addRow(new Object[] {
                a.getApplianceId(), a.getApplianceName(), a.getRoomName(),
                df2.format(a.getWattage()), df2.format(a.getDailyHours()), a.getQuantity(),
                df2.format(controller.calculateMonthlyKwh(a, days)),
                df2.format(costs.getOrDefault(key, 0.0))
            });
        }

        billTableModel.setRowCount(0);
        String energyRate = bill.totalKwh <= EstimatorController.ENERGY_TIER_LIMIT_KWH
            ? EstimatorController.ENERGY_RATE_LOW_SEN + " sen/kWh"
            : EstimatorController.ENERGY_RATE_LOW_SEN + " / " + EstimatorController.ENERGY_RATE_HIGH_SEN + " sen/kWh";
        billTableModel.addRow(new Object[] { "Energy charge (" + df2.format(bill.totalKwh) + " kWh)",
            energyRate, df2.format(bill.energyChargeRm) });
        billTableModel.addRow(new Object[] { "Capacity charge",
            EstimatorController.CAPACITY_RATE_SEN + " sen/kWh", df2.format(bill.capacityChargeRm) });
        billTableModel.addRow(new Object[] { "Network charge",
            EstimatorController.NETWORK_RATE_SEN + " sen/kWh", df2.format(bill.networkChargeRm) });
        billTableModel.addRow(new Object[] { "Retail charge",
            bill.retailChargeRm == 0 ? "Waived (<= 600 kWh)" : "RM 10.00 / month", df2.format(bill.retailChargeRm) });
        billTableModel.addRow(new Object[] { "TOTAL ESTIMATED BILL", "", df2.format(bill.totalRm) });
    }

    private void updateHogTable(List<HogResult> hogs, double totalSavings) {
        hogTableModel.setRowCount(0);
        int rank = 1;
        for (HogResult h : hogs) {
            hogTableModel.addRow(new Object[] {
                "#" + rank++, h.appliance.getApplianceName(), h.appliance.getRoomName(),
                df2.format(h.monthlyKwh), df2.format(h.hoursCut), df2.format(h.kwhSaved),
                "RM " + df2.format(h.rmSaved), "RM " + df2.format(h.rmSaved * 12)
            });
        }
        if (hogs.isEmpty()) {
            lblHogSummary.setText("Add some appliances to see your Energy Hogs.");
        } else {
            lblHogSummary.setText("Cut all " + hogs.size() + " Energy Hogs by "
                + EstimatorController.HOG_REDUCTION_HOURS + " h/day to save RM " + df2.format(totalSavings)
                + " per month (about RM " + df2.format(totalSavings * 12) + " per year).");
        }
    }

    private void refreshHistory() {
        List<MonthlyReading> history = controller.getMonthlyHistory(userId);

        historyTableModel.setRowCount(0);
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        for (MonthlyReading r : history) {
            historyTableModel.addRow(new Object[] {
                r.getReadingId(), r.getBillingMonth(), df2.format(r.getTotalKwh()),
                df2.format(r.getEstimatedCostRm()), df2.format(r.getPotentialSavingsRm())
            });
            data.addValue(r.getEstimatedCostRm(), "Estimated Cost (RM)", r.getBillingMonth());
            data.addValue(r.getPotentialSavingsRm(), "Potential Savings (RM)", r.getBillingMonth());
        }

        JFreeChart chart = ChartFactory.createLineChart("Monthly Bill History", "Month", "RM",
            data, PlotOrientation.VERTICAL, true, true, false);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.setNoDataMessage("No saved months yet. Click \"Save This Month\".");
        LineAndShapeRenderer lineRenderer = (LineAndShapeRenderer) plot.getRenderer();
        lineRenderer.setDefaultShapesVisible(true);
        lineRenderer.setDefaultStroke(new BasicStroke(2.5f));
        lineRenderer.setAutoPopulateSeriesStroke(false);
        lineRenderer.setSeriesPaint(0, ORANGE);
        lineRenderer.setSeriesPaint(1, GREEN);
        historyChartPanel.setChart(chart);
    }

    private void saveCurrentMonth() {
        String month = txtMonth.getText().trim();
        if (!month.matches("^\\d{4}-(0[1-9]|1[0-2])$")) {
            JOptionPane.showMessageDialog(this, "Please enter the billing month as YYYY-MM (e.g. 2026-12).",
                "Invalid Month", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (controller.readingExists(userId, month)) {
            int choice = JOptionPane.showConfirmDialog(this,
                "A reading for " + month + " already exists. Overwrite it with the current estimate?",
                "Overwrite Reading", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        int days = (Integer) spnDays.getValue();
        MonthlyReading reading = controller.buildCurrentReading(userId, month, days);
        if (controller.saveMonthlyReading(reading)) {
            JOptionPane.showMessageDialog(this, "Saved " + month + " (" + reading.getReadingId() + "): "
                + df2.format(reading.getTotalKwh()) + " kWh, RM " + df2.format(reading.getEstimatedCostRm()));
            refreshHistory();
        } else {
            JOptionPane.showMessageDialog(this, "Could not save the reading. Check the database connection.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(TEAL);
        lbl.setBorder(new EmptyBorder(0, 2, 6, 2));
        return lbl;
    }

    private JButton styleButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    /** Quick test without logging in: opens the dashboard for sample user C001. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardChartFrame("C001").setVisible(true));
    }
}
