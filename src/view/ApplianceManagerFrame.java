package view;

import controller.ApplianceController;
import controller.RoomController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Appliance;
import model.Room;

public class ApplianceManagerFrame extends JFrame {

    private final String userId;
    private final ApplianceController applianceController = new ApplianceController();
    private final RoomController roomController = new RoomController();

    private final JTextField searchField = new JTextField(14);
    private final JComboBox<RoomItem> filterRoomCombo = new JComboBox<>();
    private final JCheckBox deletedOnlyCheck = new JCheckBox("Show Soft-Deleted");

    private final JTextField nameField = new JTextField(14);
    private final JComboBox<RoomItem> formRoomCombo = new JComboBox<>();
    private final JTextField wattageField = new JTextField(7);
    private final JTextField hoursField = new JTextField(6);
    private final JTextField qtyField = new JTextField("1", 5);

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[]{"ID", "Name", "Room", "Room ID", "Wattage (W)", "Hours/Day", "Qty", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private String selectedApplianceId = null;

    private static class RoomItem {
        final String id;
        final String name;
        RoomItem(String id, String name) {
            this.id = id;
            this.name = name;
        }
        @Override
        public String toString() {
            return name;
        }
    }

    public ApplianceManagerFrame(String userId) {
        this.userId = userId;
        setTitle("Appliance Manager - Wattage Estimator");
        setSize(960, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
        loadRooms();
        loadAppliances();
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        // 顶部：导航栏 + 搜索栏
        JPanel topContainer = new JPanel(new BorderLayout());

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRooms = new JButton("Rooms");
        JButton btnAppliances = new JButton("Appliances");
        JButton btnDashboard = new JButton("Charts & Estimator");
        btnAppliances.setEnabled(false);

        btnRooms.addActionListener(e -> {
            new RoomManagerFrame(userId).setVisible(true);
            dispose();
        });
        btnDashboard.addActionListener(e -> {
            new DashboardChartFrame(userId).setVisible(true);
            dispose();
        });
        navBar.add(btnRooms);
        navBar.add(btnAppliances);
        navBar.add(btnDashboard);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        btnSearch.addActionListener(e -> loadAppliances());
        deletedOnlyCheck.addActionListener(e -> loadAppliances());
        btnReset.addActionListener(e -> {
            searchField.setText("");
            filterRoomCombo.setSelectedIndex(0);
            deletedOnlyCheck.setSelected(false);
            loadAppliances();
        });

        searchBar.add(new JLabel("Keyword:"));
        searchBar.add(searchField);
        searchBar.add(new JLabel("Room:"));
        searchBar.add(filterRoomCombo);
        searchBar.add(deletedOnlyCheck);
        searchBar.add(btnSearch);
        searchBar.add(btnReset);

        topContainer.add(navBar, BorderLayout.NORTH);
        topContainer.add(searchBar, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // 中间：主 JTable
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedApplianceId = tableModel.getValueAt(row, 0).toString();
                nameField.setText(tableModel.getValueAt(row, 1).toString());
                String roomId = tableModel.getValueAt(row, 3).toString();
                selectRoomInCombo(formRoomCombo, roomId);
                wattageField.setText(tableModel.getValueAt(row, 4).toString());
                hoursField.setText(tableModel.getValueAt(row, 5).toString());
                qtyField.setText(tableModel.getValueAt(row, 6).toString());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 底部：表单 + CRUD / 软删除 / 恢复按钮
        JPanel bottomContainer = new JPanel(new BorderLayout());

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Room:"));
        formPanel.add(formRoomCombo);
        formPanel.add(new JLabel("Watts:"));
        formPanel.add(wattageField);
        formPanel.add(new JLabel("Hrs/Day:"));
        formPanel.add(hoursField);
        formPanel.add(new JLabel("Qty:"));
        formPanel.add(qtyField);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnSoftDelete = new JButton("Soft Delete");
        JButton btnRestore = new JButton("Restore");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnSoftDelete.addActionListener(e -> onSoftDelete());
        btnRestore.addActionListener(e -> onRestore());
        btnClear.addActionListener(e -> clearForm());

        actionPanel.add(btnAdd);
        actionPanel.add(btnUpdate);
        actionPanel.add(btnSoftDelete);
        actionPanel.add(btnRestore);
        actionPanel.add(btnClear);

        bottomContainer.add(formPanel, BorderLayout.NORTH);
        bottomContainer.add(actionPanel, BorderLayout.SOUTH);
        add(bottomContainer, BorderLayout.SOUTH);
    }

    private void loadRooms() {
        filterRoomCombo.removeAllItems();
        formRoomCombo.removeAllItems();
        filterRoomCombo.addItem(new RoomItem("ALL", "All Rooms"));

        List<Room> rooms = roomController.getRoomsByUser(userId);
        for (Room r : rooms) {
            RoomItem item = new RoomItem(r.getRoomId(), r.getRoomName());
            filterRoomCombo.addItem(item);
            formRoomCombo.addItem(item);
        }
    }

    private void loadAppliances() {
        tableModel.setRowCount(0);
        RoomItem selectedFilter = (RoomItem) filterRoomCombo.getSelectedItem();
        String roomId = selectedFilter != null ? selectedFilter.id : "ALL";
        boolean deletedOnly = deletedOnlyCheck.isSelected();

        List<Appliance> list = applianceController.searchAppliances(
            userId, searchField.getText(), roomId, deletedOnly
        );
        for (Appliance a : list) {
            tableModel.addRow(new Object[]{
                a.getApplianceId(),
                a.getApplianceName(),
                a.getRoomName() != null ? a.getRoomName() : a.getRoomId(),
                a.getRoomId(),
                a.getWattage(),
                a.getDailyHours(),
                a.getQuantity(),
                deletedOnly ? "Soft-Deleted" : "Active"
            });
        }
    }

    private void selectRoomInCombo(JComboBox<RoomItem> combo, String roomId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id.equals(roomId)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private Appliance readForm(String applianceId) {
        String name = nameField.getText().trim();
        RoomItem room = (RoomItem) formRoomCombo.getSelectedItem();
        if (name.isEmpty() || room == null) {
            JOptionPane.showMessageDialog(this, "Please enter appliance name and select a room.");
            return null;
        }
        try {
            double watts = Double.parseDouble(wattageField.getText().trim());
            double hours = Double.parseDouble(hoursField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            if (watts <= 0 || hours < 0 || qty <= 0) {
                JOptionPane.showMessageDialog(this, "Wattage/Qty must be > 0 and hours must be >= 0.");
                return null;
            }
            Appliance a = new Appliance(applianceId, userId, room.id, name, watts, hours, qty, 0);
            a.setRoomName(room.name);
            return a;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for wattage, hours, and quantity.");
            return null;
        }
    }

    private void onAdd() {
        Appliance a = readForm(null);
        if (a != null && applianceController.addAppliance(a)) {
            loadAppliances();
            clearForm();
        } else if (a != null) {
            JOptionPane.showMessageDialog(this, "Failed to add appliance.");
        }
    }

    private void onUpdate() {
        if (selectedApplianceId == null) {
            JOptionPane.showMessageDialog(this, "Please select an appliance first.");
            return;
        }
        Appliance a = readForm(selectedApplianceId);
        if (a != null && applianceController.updateAppliance(a)) {
            loadAppliances();
            clearForm();
        } else if (a != null) {
            JOptionPane.showMessageDialog(this, "Failed to update appliance.");
        }
    }

    private void onSoftDelete() {
        if (selectedApplianceId == null) {
            JOptionPane.showMessageDialog(this, "Please select an appliance first.");
            return;
        }
        if (applianceController.softDeleteAppliance(selectedApplianceId)) {
            loadAppliances();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to soft-delete appliance.");
        }
    }

    private void onRestore() {
        if (selectedApplianceId == null) {
            JOptionPane.showMessageDialog(this, "Please select a soft-deleted appliance first.");
            return;
        }
        if (applianceController.restoreAppliance(selectedApplianceId)) {
            loadAppliances();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to restore appliance.");
        }
    }

    private void clearForm() {
        selectedApplianceId = null;
        nameField.setText("");
        wattageField.setText("");
        hoursField.setText("");
        qtyField.setText("1");
        table.clearSelection();
    }
}
