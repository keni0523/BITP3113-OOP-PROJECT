package view;

import controller.RoomController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Room;

public class RoomManagerFrame extends JFrame {

    private final String userId;
    private final RoomController roomController = new RoomController();

    private final JTextField roomNameField = new JTextField(20);
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new Object[]{"Room ID", "Room Name"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private String selectedRoomId = null;

    public RoomManagerFrame(String userId) {
        this.userId = userId;
        setTitle("Room Manager - Wattage Estimator");
        setSize(760, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
        loadRooms();
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        // 顶部导航栏
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRooms = new JButton("Rooms");
        JButton btnAppliances = new JButton("Appliances");
        JButton btnDashboard = new JButton("Charts & Estimator");
        btnRooms.setEnabled(false);

        btnAppliances.addActionListener(e -> {
            new ApplianceManagerFrame(userId).setVisible(true);
            dispose();
        });
        btnDashboard.addActionListener(e -> {
            new DashboardChartFrame(userId).setVisible(true);
            dispose();
        });
        navBar.add(btnRooms);
        navBar.add(btnAppliances);
        navBar.add(btnDashboard);
        add(navBar, BorderLayout.NORTH);

        // 中间表格
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedRoomId = tableModel.getValueAt(row, 0).toString();
                roomNameField.setText(tableModel.getValueAt(row, 1).toString());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 底部表单与操作按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> clearForm());

        bottomPanel.add(new JLabel("Room Name:"));
        bottomPanel.add(roomNameField);
        bottomPanel.add(btnAdd);
        bottomPanel.add(btnUpdate);
        bottomPanel.add(btnDelete);
        bottomPanel.add(btnClear);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadRooms() {
        tableModel.setRowCount(0);
        List<Room> rooms = roomController.getRoomsByUser(userId);
        for (Room r : rooms) {
            tableModel.addRow(new Object[]{r.getRoomId(), r.getRoomName()});
        }
    }

    private void onAdd() {
        String name = roomNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a room name.");
            return;
        }
        if (roomController.addRoom(userId, name)) {
            loadRooms();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add room.");
        }
    }

    private void onUpdate() {
        if (selectedRoomId == null) {
            JOptionPane.showMessageDialog(this, "Please select a room first.");
            return;
        }
        String name = roomNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Room name cannot be empty.");
            return;
        }
        if (roomController.updateRoom(selectedRoomId, name)) {
            loadRooms();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update room.");
        }
    }

    private void onDelete() {
        if (selectedRoomId == null) {
            JOptionPane.showMessageDialog(this, "Please select a room first.");
            return;
        }
        int activeCount = roomController.countActiveAppliancesInRoom(selectedRoomId);
        if (activeCount > 0) {
            JOptionPane.showMessageDialog(this,
                "This room still has " + activeCount + " active appliance(s). Move or soft-delete them first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete room " + selectedRoomId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && roomController.deleteRoom(selectedRoomId)) {
            loadRooms();
            clearForm();
        }
    }

    private void clearForm() {
        selectedRoomId = null;
        roomNameField.setText("");
        table.clearSelection();
    }
}
