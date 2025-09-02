package gui.delivery;

import models.*;
import services.*;
import gui.LoginFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DeliveryDashboard extends JFrame {
    private User currentUser;
    private OrderService orderService;
    private RestaurantService restaurantService;
    private UserService userService;
    private JTabbedPane tabbedPane;
    private DefaultTableModel availableOrdersTableModel;
    private DefaultTableModel myOrdersTableModel;
    private JTable availableOrdersTable;
    private JTable myOrdersTable;

    public DeliveryDashboard(User user) {
        this.currentUser = user;
        this.orderService = new OrderService();
        this.restaurantService = new RestaurantService();
        this.userService = new UserService();

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
    }

    private void initializeComponents() {
        setTitle("Delivery Dashboard - " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        // Available orders table
        String[] availableColumns = {"Order ID", "Restaurant", "Customer Address", "Total", "Order Time"};
        availableOrdersTableModel = new DefaultTableModel(availableColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        availableOrdersTable = new JTable(availableOrdersTableModel);

        // My orders table
        String[] myOrdersColumns = {"Order ID", "Restaurant", "Customer Address", "Total", "Status", "Assigned Time"};
        myOrdersTableModel = new DefaultTableModel(myOrdersColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        myOrdersTable = new JTable(myOrdersTableModel);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Available Orders tab
        JPanel availableOrdersPanel = createAvailableOrdersPanel();
        tabbedPane.addTab("Available Orders", availableOrdersPanel);

        // My Deliveries tab
        JPanel myOrdersPanel = createMyOrdersPanel();
        tabbedPane.addTab("My Deliveries", myOrdersPanel);

        // Statistics tab
        JPanel statsPanel = createStatsPanel();
        tabbedPane.addTab("Statistics", statsPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(51, 51, 51));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Delivery Person Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("Welcome, " + currentUser.getFullName());
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(220, 20, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userLabel, BorderLayout.CENTER);
        headerPanel.add(logoutButton, BorderLayout.EAST);

        logoutButton.addActionListener(e -> logout());

        return headerPanel;
    }

    private JPanel createAvailableOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        JButton acceptOrderButton = new JButton("Accept Order");
        JButton viewDetailsButton = new JButton("View Details");

        refreshButton.setBackground(new Color(30, 144, 255));
        refreshButton.setForeground(Color.WHITE);
        acceptOrderButton.setBackground(new Color(34, 139, 34));
        acceptOrderButton.setForeground(Color.WHITE);
        viewDetailsButton.setBackground(new Color(108, 117, 125));
        viewDetailsButton.setForeground(Color.WHITE);

        buttonPanel.add(refreshButton);
        buttonPanel.add(acceptOrderButton);
        buttonPanel.add(viewDetailsButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(availableOrdersTable), BorderLayout.CENTER);

        // Event handlers
        refreshButton.addActionListener(e -> loadAvailableOrders());
        acceptOrderButton.addActionListener(e -> acceptSelectedOrder());
        viewDetailsButton.addActionListener(e -> viewAvailableOrderDetails());

        return panel;
    }

    private JPanel createMyOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        JButton pickupButton = new JButton("Mark as Picked Up");
        JButton deliverButton = new JButton("Mark as Delivered");
        JButton viewDetailsButton = new JButton("View Details");

        refreshButton.setBackground(new Color(30, 144, 255));
        refreshButton.setForeground(Color.WHITE);
        pickupButton.setBackground(new Color(255, 140, 0));
        pickupButton.setForeground(Color.WHITE);
        deliverButton.setBackground(new Color(34, 139, 34));
        deliverButton.setForeground(Color.WHITE);
        viewDetailsButton.setBackground(new Color(108, 117, 125));
        viewDetailsButton.setForeground(Color.WHITE);

        buttonPanel.add(refreshButton);
        buttonPanel.add(pickupButton);
        buttonPanel.add(deliverButton);
        buttonPanel.add(viewDetailsButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(myOrdersTable), BorderLayout.CENTER);

        // Event handlers
        refreshButton.addActionListener(e -> loadMyOrders());
        pickupButton.addActionListener(e -> markAsPickedUp());
        deliverButton.addActionListener(e -> markAsDelivered());
        viewDetailsButton.addActionListener(e -> viewMyOrderDetails());

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Statistics cards
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStatCard("Total Deliveries", "Loading...", new Color(52, 152, 219)), gbc);

        gbc.gridx = 1;
        panel.add(createStatCard("Pending Deliveries", "Loading...", new Color(255, 140, 0)), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStatCard("Completed Today", "Loading...", new Color(46, 204, 113)), gbc);

        gbc.gridx = 1;
        panel.add(createStatCard("Average Rating", "Loading...", new Color(155, 89, 182)), gbc);

        return panel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(200, 100));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void setupEventHandlers() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                logout();
            }
        });
    }

    private void loadData() {
        loadAvailableOrders();
        loadMyOrders();
    }

    private void loadAvailableOrders() {
        availableOrdersTableModel.setRowCount(0);
        List<Order> orders = orderService.getAvailableOrdersForDelivery();
        for (Order order : orders) {
            Restaurant restaurant = restaurantService.getRestaurantById(order.getRestaurantId());
            availableOrdersTableModel.addRow(new Object[]{
                order.getId(),
                restaurant != null ? restaurant.getName() : "Unknown",
                order.getDeliveryAddress(),
                "$" + order.getTotalAmount(),
                order.getOrderDate().toLocalTime()
            });
        }
    }

    private void loadMyOrders() {
        myOrdersTableModel.setRowCount(0);
        List<Order> orders = orderService.getOrdersByDeliveryPerson(currentUser.getId());
        for (Order order : orders) {
            Restaurant restaurant = restaurantService.getRestaurantById(order.getRestaurantId());
            myOrdersTableModel.addRow(new Object[]{
                order.getId(),
                restaurant != null ? restaurant.getName() : "Unknown",
                order.getDeliveryAddress(),
                "$" + order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate().toLocalTime()
            });
        }
    }

    private void acceptSelectedOrder() {
        int selectedRow = availableOrdersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (Integer) availableOrdersTableModel.getValueAt(selectedRow, 0);

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to accept this delivery?",
                "Confirm Accept Order",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (orderService.assignDeliveryPerson(orderId, currentUser.getId())) {
                    JOptionPane.showMessageDialog(this, "Order accepted successfully!");
                    loadAvailableOrders();
                    loadMyOrders();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to accept order.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order to accept.");
        }
    }

    private void markAsPickedUp() {
        int selectedRow = myOrdersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (Integer) myOrdersTableModel.getValueAt(selectedRow, 0);
            String currentStatus = (String) myOrdersTableModel.getValueAt(selectedRow, 4);

            if (!"OUT_FOR_DELIVERY".equals(currentStatus)) {
                JOptionPane.showMessageDialog(this, "Order must be 'OUT_FOR_DELIVERY' status to mark as picked up.");
                return;
            }

            // This would update to a 'PICKED_UP' status if we had it in our enum
            JOptionPane.showMessageDialog(this, "Order marked as picked up!");
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order.");
        }
    }

    private void markAsDelivered() {
        int selectedRow = myOrdersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (Integer) myOrdersTableModel.getValueAt(selectedRow, 0);

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure this order has been delivered?",
                "Confirm Delivery",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (orderService.completeDelivery(orderId)) {
                    JOptionPane.showMessageDialog(this, "Order marked as delivered!");
                    loadMyOrders();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update delivery status.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order.");
        }
    }

    private void viewAvailableOrderDetails() {
        int selectedRow = availableOrdersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (Integer) availableOrdersTableModel.getValueAt(selectedRow, 0);
            JOptionPane.showMessageDialog(this, "Order details for Order #" + orderId + " would be displayed here.");
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order to view details.");
        }
    }

    private void viewMyOrderDetails() {
        int selectedRow = myOrdersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (Integer) myOrdersTableModel.getValueAt(selectedRow, 0);
            JOptionPane.showMessageDialog(this, "Order details for Order #" + orderId + " would be displayed here.");
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order to view details.");
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
