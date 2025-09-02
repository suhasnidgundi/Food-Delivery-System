package gui.restaurant;

import models.User;
import models.Restaurant;
import models.MenuItem;
import models.Order;
import services.*;
import gui.LoginFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;

public class RestaurantDashboard extends JFrame {
    private User currentUser;
    private Restaurant restaurant;
    private RestaurantService restaurantService;
    private MenuItemService menuItemService;
    private OrderService orderService;
    private JTabbedPane tabbedPane;
    private DefaultTableModel menuTableModel;
    private DefaultTableModel ordersTableModel;
    private JTable menuTable;
    private JTable ordersTable;
    private JLabel restaurantInfoLabel;

    public RestaurantDashboard(User user) {
        this.currentUser = user;
        this.restaurantService = new RestaurantService();
        this.menuItemService = new MenuItemService();
        this.orderService = new OrderService();

        // Get restaurant for this manager
        this.restaurant = restaurantService.getRestaurantByManagerId(user.getId());

        if (restaurant == null) {
            JOptionPane.showMessageDialog(null, "No restaurant assigned to this manager.", "Error", JOptionPane.ERROR_MESSAGE);
            new LoginFrame().setVisible(true);
            return;
        }

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
    }

    private void initializeComponents() {
        setTitle("Restaurant Dashboard - " + restaurant.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        // Menu table
        String[] menuColumns = {"ID", "Name", "Description", "Price", "Category", "Available"};
        menuTableModel = new DefaultTableModel(menuColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        menuTable = new JTable(menuTableModel);

        // Orders table
        String[] orderColumns = {"Order ID", "Customer", "Total", "Status", "Order Date", "Items"};
        ordersTableModel = new DefaultTableModel(orderColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(ordersTableModel);

        restaurantInfoLabel = new JLabel();
        restaurantInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Menu Management tab
        JPanel menuPanel = createMenuPanel();
        tabbedPane.addTab("Menu Management", menuPanel);

        // Orders tab
        JPanel ordersPanel = createOrdersPanel();
        tabbedPane.addTab("Orders", ordersPanel);

        // Restaurant Info tab
        JPanel infoPanel = createInfoPanel();
        tabbedPane.addTab("Restaurant Info", infoPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(51, 51, 51));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Restaurant Manager Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("Managing: " + restaurant.getName());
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

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addItemButton = new JButton("Add Menu Item");
        JButton editItemButton = new JButton("Edit Item");
        JButton deleteItemButton = new JButton("Delete Item");
        JButton toggleAvailabilityButton = new JButton("Toggle Availability");
        JButton refreshButton = new JButton("Refresh");

        addItemButton.setBackground(new Color(34, 139, 34));
        addItemButton.setForeground(Color.WHITE);
        editItemButton.setBackground(new Color(30, 144, 255));
        editItemButton.setForeground(Color.WHITE);
        deleteItemButton.setBackground(new Color(220, 20, 60));
        deleteItemButton.setForeground(Color.WHITE);
        toggleAvailabilityButton.setBackground(new Color(255, 140, 0));
        toggleAvailabilityButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(108, 117, 125));
        refreshButton.setForeground(Color.WHITE);

        buttonPanel.add(addItemButton);
        buttonPanel.add(editItemButton);
        buttonPanel.add(deleteItemButton);
        buttonPanel.add(toggleAvailabilityButton);
        buttonPanel.add(refreshButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        // Event handlers
        addItemButton.addActionListener(e -> openAddMenuItemDialog());
        editItemButton.addActionListener(e -> editSelectedMenuItem());
        deleteItemButton.addActionListener(e -> deleteSelectedMenuItem());
        toggleAvailabilityButton.addActionListener(e -> toggleItemAvailability());
        refreshButton.addActionListener(e -> loadMenuItems());

        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        JButton updateStatusButton = new JButton("Update Status");
        JButton viewDetailsButton = new JButton("View Details");

        refreshButton.setBackground(new Color(30, 144, 255));
        refreshButton.setForeground(Color.WHITE);
        updateStatusButton.setBackground(new Color(34, 139, 34));
        updateStatusButton.setForeground(Color.WHITE);
        viewDetailsButton.setBackground(new Color(108, 117, 125));
        viewDetailsButton.setForeground(Color.WHITE);

        buttonPanel.add(refreshButton);
        buttonPanel.add(updateStatusButton);
        buttonPanel.add(viewDetailsButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        // Event handlers
        refreshButton.addActionListener(e -> loadOrders());
        updateStatusButton.addActionListener(e -> updateOrderStatus());
        viewDetailsButton.addActionListener(e -> viewOrderDetails());

        return panel;
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Restaurant info form
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Restaurant Name:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(restaurant.getName(), 20);
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        JTextField addressField = new JTextField(restaurant.getAddress(), 20);
        panel.add(addressField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        JTextField phoneField = new JTextField(restaurant.getPhone(), 20);
        panel.add(phoneField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        JTextField emailField = new JTextField(restaurant.getEmail() != null ? restaurant.getEmail() : "", 20);
        panel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        JTextArea descriptionArea = new JTextArea(restaurant.getDescription() != null ? restaurant.getDescription() : "", 3, 20);
        descriptionArea.setLineWrap(true);
        panel.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridx = 1; gbc.gridy = 5;
        JButton updateButton = new JButton("Update Restaurant Info");
        updateButton.setBackground(new Color(34, 139, 34));
        updateButton.setForeground(Color.WHITE);
        panel.add(updateButton, gbc);

        updateButton.addActionListener(e -> {
            restaurant.setName(nameField.getText());
            restaurant.setAddress(addressField.getText());
            restaurant.setPhone(phoneField.getText());
            restaurant.setEmail(emailField.getText());
            restaurant.setDescription(descriptionArea.getText());

            if (restaurantService.updateRestaurant(restaurant)) {
                JOptionPane.showMessageDialog(this, "Restaurant information updated successfully!");
                setTitle("Restaurant Dashboard - " + restaurant.getName());
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update restaurant information.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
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
        loadMenuItems();
        loadOrders();
    }

    private void loadMenuItems() {
        menuTableModel.setRowCount(0);
        List<MenuItem> menuItems = menuItemService.getMenuItemsByRestaurant(restaurant.getId());
        for (MenuItem item : menuItems) {
            menuTableModel.addRow(new Object[]{
                item.getId(),
                item.getName(),
                item.getDescription(),
                "$" + item.getPrice(),
                item.getCategory(),
                item.isAvailable() ? "Yes" : "No"
            });
        }
    }

    private void loadOrders() {
        ordersTableModel.setRowCount(0);
        List<Order> orders = orderService.getOrdersByRestaurant(restaurant.getId());
        for (Order order : orders) {
            ordersTableModel.addRow(new Object[]{
                order.getId(),
                "Customer #" + order.getCustomerId(),
                "$" + order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate().toLocalDate(),
                order.getOrderItems() != null ? order.getOrderItems().size() + " items" : "N/A"
            });
        }
    }

    private void openAddMenuItemDialog() {
        new AddMenuItemDialog(this, menuItemService, restaurant.getId()).setVisible(true);
        loadMenuItems();
    }

    private void editSelectedMenuItem() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow >= 0) {
            int menuItemId = (Integer) menuTableModel.getValueAt(selectedRow, 0);
            MenuItem menuItem = menuItemService.getMenuItemById(menuItemId);
            if (menuItem != null) {
                new EditMenuItemDialog(this, menuItemService, menuItem).setVisible(true);
                loadMenuItems();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a menu item to edit.");
        }
    }

    private void deleteSelectedMenuItem() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow >= 0) {
            int menuItemId = (Integer) menuTableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this menu item?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (menuItemService.deleteMenuItem(menuItemId)) {
                    JOptionPane.showMessageDialog(this, "Menu item deleted successfully.");
                    loadMenuItems();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete menu item.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a menu item to delete.");
        }
    }

    private void toggleItemAvailability() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow >= 0) {
            int menuItemId = (Integer) menuTableModel.getValueAt(selectedRow, 0);
            MenuItem menuItem = menuItemService.getMenuItemById(menuItemId);
            if (menuItem != null) {
                menuItem.setAvailable(!menuItem.isAvailable());
                if (menuItemService.updateMenuItem(menuItem)) {
                    JOptionPane.showMessageDialog(this, "Item availability updated.");
                    loadMenuItems();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update item availability.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a menu item.");
        }
    }

    private void updateOrderStatus() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (Integer) ordersTableModel.getValueAt(selectedRow, 0);
            String currentStatus = (String) ordersTableModel.getValueAt(selectedRow, 3);

            Order.OrderStatus[] availableStatuses = {
                Order.OrderStatus.CONFIRMED,
                Order.OrderStatus.PREPARING,
                Order.OrderStatus.READY,
                Order.OrderStatus.CANCELLED
            };

            Order.OrderStatus newStatus = (Order.OrderStatus) JOptionPane.showInputDialog(
                this,
                "Select new order status:",
                "Update Order Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                availableStatuses,
                availableStatuses[0]
            );

            if (newStatus != null) {
                if (orderService.updateOrderStatus(orderId, newStatus)) {
                    JOptionPane.showMessageDialog(this, "Order status updated successfully.");
                    loadOrders();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update order status.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order to update.");
        }
    }

    private void viewOrderDetails() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (Integer) ordersTableModel.getValueAt(selectedRow, 0);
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
