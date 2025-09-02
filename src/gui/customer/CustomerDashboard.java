package gui.customer;

import models.User;
import models.Restaurant;
import models.MenuItem;
import models.Order;
import models.OrderItem;
import services.*;
import gui.LoginFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerDashboard extends JFrame {
    private User currentUser;
    private RestaurantService restaurantService;
    private MenuItemService menuItemService;
    private OrderService orderService;
    private JTabbedPane tabbedPane;
    private JList<Restaurant> restaurantList;
    private DefaultListModel<Restaurant> restaurantListModel;
    private JTable menuTable;
    private DefaultTableModel menuTableModel;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JTable ordersTable;
    private DefaultTableModel ordersTableModel;
    private JLabel totalLabel;
    private Map<Integer, Integer> cart; // menuItemId -> quantity
    private Restaurant selectedRestaurant;

    public CustomerDashboard(User user) {
        this.currentUser = user;
        this.restaurantService = new RestaurantService();
        this.menuItemService = new MenuItemService();
        this.orderService = new OrderService();
        this.cart = new HashMap<>();

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
    }

    private void initializeComponents() {
        setTitle("Customer Dashboard - " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        // Restaurant list
        restaurantListModel = new DefaultListModel<>();
        restaurantList = new JList<>(restaurantListModel);
        restaurantList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Menu table
        String[] menuColumns = {"ID", "Name", "Description", "Price", "Category"};
        menuTableModel = new DefaultTableModel(menuColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        menuTable = new JTable(menuTableModel);

        // Cart table
        String[] cartColumns = {"Item", "Price", "Quantity", "Subtotal"};
        cartTableModel = new DefaultTableModel(cartColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);

        // Orders table
        String[] orderColumns = {"Order ID", "Restaurant", "Total", "Status", "Date"};
        ordersTableModel = new DefaultTableModel(orderColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(ordersTableModel);

        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Browse tab
        JPanel browsePanel = createBrowsePanel();
        tabbedPane.addTab("Browse Restaurants", browsePanel);

        // Cart tab
        JPanel cartPanel = createCartPanel();
        tabbedPane.addTab("Shopping Cart", cartPanel);

        // Orders tab
        JPanel ordersPanel = createOrdersPanel();
        tabbedPane.addTab("My Orders", ordersPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(51, 51, 51));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Customer Dashboard");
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

    private JPanel createBrowsePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Left panel - Restaurant list
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Restaurants"));
        leftPanel.setPreferredSize(new Dimension(300, 0));
        leftPanel.add(new JScrollPane(restaurantList), BorderLayout.CENTER);

        // Right panel - Menu
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Menu"));

        JPanel menuButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addToCartButton = new JButton("Add to Cart");
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        addToCartButton.setBackground(new Color(34, 139, 34));
        addToCartButton.setForeground(Color.WHITE);
        addToCartButton.setFocusPainted(false);

        menuButtonPanel.add(new JLabel("Quantity:"));
        menuButtonPanel.add(quantitySpinner);
        menuButtonPanel.add(addToCartButton);

        rightPanel.add(menuButtonPanel, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);

        // Event handlers
        restaurantList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedRestaurant = restaurantList.getSelectedValue();
                if (selectedRestaurant != null) {
                    loadMenuItems(selectedRestaurant.getId());
                }
            }
        });

        addToCartButton.addActionListener(e -> {
            int selectedRow = menuTable.getSelectedRow();
            if (selectedRow >= 0) {
                int menuItemId = (Integer) menuTableModel.getValueAt(selectedRow, 0);
                int quantity = (Integer) quantitySpinner.getValue();
                addToCart(menuItemId, quantity);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a menu item.");
            }
        });

        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton removeButton = new JButton("Remove Item");
        JButton clearButton = new JButton("Clear Cart");
        JButton checkoutButton = new JButton("Checkout");

        removeButton.setBackground(new Color(255, 140, 0));
        removeButton.setForeground(Color.WHITE);
        clearButton.setBackground(new Color(220, 20, 60));
        clearButton.setForeground(Color.WHITE);
        checkoutButton.setBackground(new Color(34, 139, 34));
        checkoutButton.setForeground(Color.WHITE);

        buttonPanel.add(removeButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(checkoutButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.WEST);
        bottomPanel.add(totalLabel, BorderLayout.EAST);

        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Event handlers
        removeButton.addActionListener(e -> removeFromCart());
        clearButton.addActionListener(e -> clearCart());
        checkoutButton.addActionListener(e -> checkout());

        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        JButton viewDetailsButton = new JButton("View Details");

        refreshButton.setBackground(new Color(30, 144, 255));
        refreshButton.setForeground(Color.WHITE);
        viewDetailsButton.setBackground(new Color(34, 139, 34));
        viewDetailsButton.setForeground(Color.WHITE);

        buttonPanel.add(refreshButton);
        buttonPanel.add(viewDetailsButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        // Event handlers
        refreshButton.addActionListener(e -> loadOrders());
        viewDetailsButton.addActionListener(e -> viewOrderDetails());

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
        loadRestaurants();
        loadOrders();
    }

    private void loadRestaurants() {
        restaurantListModel.clear();
        List<Restaurant> restaurants = restaurantService.getAllActiveRestaurants();
        for (Restaurant restaurant : restaurants) {
            restaurantListModel.addElement(restaurant);
        }
    }

    private void loadMenuItems(int restaurantId) {
        menuTableModel.setRowCount(0);
        List<MenuItem> menuItems = menuItemService.getAvailableMenuItemsByRestaurant(restaurantId);
        for (MenuItem item : menuItems) {
            menuTableModel.addRow(new Object[]{
                item.getId(),
                item.getName(),
                item.getDescription(),
                "$" + item.getPrice(),
                item.getCategory()
            });
        }
    }

    private void loadOrders() {
        ordersTableModel.setRowCount(0);
        List<Order> orders = orderService.getOrdersByCustomer(currentUser.getId());
        for (Order order : orders) {
            Restaurant restaurant = restaurantService.getRestaurantById(order.getRestaurantId());
            ordersTableModel.addRow(new Object[]{
                order.getId(),
                restaurant != null ? restaurant.getName() : "Unknown",
                "$" + order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate().toLocalDate()
            });
        }
    }

    private void addToCart(int menuItemId, int quantity) {
        cart.merge(menuItemId, quantity, Integer::sum);
        updateCartDisplay();
        JOptionPane.showMessageDialog(this, "Item added to cart!");
    }

    private void updateCartDisplay() {
        cartTableModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            MenuItem item = menuItemService.getMenuItemById(entry.getKey());
            if (item != null) {
                int quantity = entry.getValue();
                BigDecimal subtotal = item.getPrice().multiply(BigDecimal.valueOf(quantity));
                total = total.add(subtotal);

                cartTableModel.addRow(new Object[]{
                    item.getName(),
                    "$" + item.getPrice(),
                    quantity,
                    "$" + subtotal
                });
            }
        }

        totalLabel.setText("Total: $" + total);
    }

    private void removeFromCart() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow >= 0) {
            // Find the menu item ID for the selected row
            String itemName = (String) cartTableModel.getValueAt(selectedRow, 0);
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                MenuItem item = menuItemService.getMenuItemById(entry.getKey());
                if (item != null && item.getName().equals(itemName)) {
                    cart.remove(entry.getKey());
                    break;
                }
            }
            updateCartDisplay();
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to remove.");
        }
    }

    private void clearCart() {
        cart.clear();
        updateCartDisplay();
    }

    private void checkout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.");
            return;
        }

        if (selectedRestaurant == null) {
            JOptionPane.showMessageDialog(this, "Please select a restaurant first.");
            return;
        }

        String address = JOptionPane.showInputDialog(this, "Enter delivery address:", currentUser.getAddress());
        if (address == null || address.trim().isEmpty()) {
            return;
        }

        // Calculate total
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            MenuItem item = menuItemService.getMenuItemById(entry.getKey());
            if (item != null) {
                total = total.add(item.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
            }
        }

        // Create order
        Order order = new Order(currentUser.getId(), selectedRestaurant.getId(), total, address);
        int orderId = orderService.createOrder(order);

        if (orderId > 0) {
            // Add order items
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                MenuItem item = menuItemService.getMenuItemById(entry.getKey());
                if (item != null) {
                    OrderItem orderItem = new OrderItem(orderId, entry.getKey(), entry.getValue(), item.getPrice());
                    orderService.addOrderItem(orderItem);
                }
            }

            JOptionPane.showMessageDialog(this, "Order placed successfully! Order ID: " + orderId);
            clearCart();
            loadOrders();
            tabbedPane.setSelectedIndex(2); // Switch to orders tab
        } else {
            JOptionPane.showMessageDialog(this, "Failed to place order.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewOrderDetails() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int orderId = (Integer) ordersTableModel.getValueAt(selectedRow, 0);
            new OrderDetailsDialog(this, orderId, orderService, restaurantService).setVisible(true);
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
