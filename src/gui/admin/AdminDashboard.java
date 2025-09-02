package gui.admin;

import models.User;
import models.Restaurant;
import services.UserService;
import services.RestaurantService;
import gui.LoginFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AdminDashboard extends JFrame {
    private User currentUser;
    private UserService userService;
    private RestaurantService restaurantService;
    private JTabbedPane tabbedPane;
    private DefaultTableModel usersTableModel;
    private DefaultTableModel restaurantsTableModel;
    private JTable usersTable;
    private JTable restaurantsTable;

    public AdminDashboard(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        this.restaurantService = new RestaurantService();

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
    }

    private void initializeComponents() {
        setTitle("Admin Dashboard - " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        // Users table
        String[] userColumns = {"ID", "Username", "Full Name", "Email", "Role", "Active"};
        usersTableModel = new DefaultTableModel(userColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersTableModel);

        // Restaurants table
        String[] restaurantColumns = {"ID", "Name", "Address", "Phone", "Manager", "Active"};
        restaurantsTableModel = new DefaultTableModel(restaurantColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        restaurantsTable = new JTable(restaurantsTableModel);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Users tab
        JPanel usersPanel = createUsersPanel();
        tabbedPane.addTab("Users", usersPanel);

        // Restaurants tab
        JPanel restaurantsPanel = createRestaurantsPanel();
        tabbedPane.addTab("Restaurants", restaurantsPanel);

        // Statistics tab
        JPanel statsPanel = createStatsPanel();
        tabbedPane.addTab("Statistics", statsPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(51, 51, 51));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Admin Dashboard");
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

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addUserButton = new JButton("Add User");
        JButton refreshButton = new JButton("Refresh");
        JButton deactivateButton = new JButton("Deactivate User");

        addUserButton.setBackground(new Color(34, 139, 34));
        addUserButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(30, 144, 255));
        refreshButton.setForeground(Color.WHITE);
        deactivateButton.setBackground(new Color(255, 140, 0));
        deactivateButton.setForeground(Color.WHITE);

        buttonPanel.add(addUserButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(deactivateButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        // Event handlers
        addUserButton.addActionListener(e -> openAddUserDialog());
        refreshButton.addActionListener(e -> loadUsersData());
        deactivateButton.addActionListener(e -> deactivateSelectedUser());

        return panel;
    }

    private JPanel createRestaurantsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addRestaurantButton = new JButton("Add Restaurant");
        JButton refreshButton = new JButton("Refresh");
        JButton deactivateButton = new JButton("Deactivate Restaurant");

        addRestaurantButton.setBackground(new Color(34, 139, 34));
        addRestaurantButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(30, 144, 255));
        refreshButton.setForeground(Color.WHITE);
        deactivateButton.setBackground(new Color(255, 140, 0));
        deactivateButton.setForeground(Color.WHITE);

        buttonPanel.add(addRestaurantButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(deactivateButton);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(restaurantsTable), BorderLayout.CENTER);

        // Event handlers
        addRestaurantButton.addActionListener(e -> openAddRestaurantDialog());
        refreshButton.addActionListener(e -> loadRestaurantsData());
        deactivateButton.addActionListener(e -> deactivateSelectedRestaurant());

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Statistics cards
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStatCard("Total Users", "Loading...", new Color(52, 152, 219)), gbc);

        gbc.gridx = 1;
        panel.add(createStatCard("Total Restaurants", "Loading...", new Color(46, 204, 113)), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStatCard("Active Customers", "Loading...", new Color(155, 89, 182)), gbc);

        gbc.gridx = 1;
        panel.add(createStatCard("Delivery Personnel", "Loading...", new Color(230, 126, 34)), gbc);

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
        loadUsersData();
        loadRestaurantsData();
        loadStatistics();
    }

    private void loadUsersData() {
        usersTableModel.setRowCount(0);
        for (User.UserRole role : User.UserRole.values()) {
            List<User> users = userService.getUsersByRole(role);
            for (User user : users) {
                usersTableModel.addRow(new Object[]{
                    user.getId(),
                    user.getUsername(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole().name(),
                    user.isActive() ? "Yes" : "No"
                });
            }
        }
    }

    private void loadRestaurantsData() {
        restaurantsTableModel.setRowCount(0);
        List<Restaurant> restaurants = restaurantService.getAllActiveRestaurants();
        for (Restaurant restaurant : restaurants) {
            User manager = userService.getUserById(restaurant.getManagerId());
            restaurantsTableModel.addRow(new Object[]{
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                manager != null ? manager.getFullName() : "N/A",
                restaurant.isActive() ? "Yes" : "No"
            });
        }
    }

    private void loadStatistics() {
        // This would be implemented with proper statistics queries
        // For now, showing placeholder data
    }

    private void openAddUserDialog() {
        new AddUserDialog(this, userService).setVisible(true);
        loadUsersData(); // Refresh after dialog closes
    }

    private void openAddRestaurantDialog() {
        new AddRestaurantDialog(this, restaurantService, userService).setVisible(true);
        loadRestaurantsData(); // Refresh after dialog closes
    }

    private void deactivateSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow >= 0) {
            int userId = (Integer) usersTableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to deactivate this user?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (userService.deactivateUser(userId)) {
                    JOptionPane.showMessageDialog(this, "User deactivated successfully.");
                    loadUsersData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to deactivate user.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user to deactivate.");
        }
    }

    private void deactivateSelectedRestaurant() {
        int selectedRow = restaurantsTable.getSelectedRow();
        if (selectedRow >= 0) {
            int restaurantId = (Integer) restaurantsTableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to deactivate this restaurant?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (restaurantService.deactivateRestaurant(restaurantId)) {
                    JOptionPane.showMessageDialog(this, "Restaurant deactivated successfully.");
                    loadRestaurantsData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to deactivate restaurant.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a restaurant to deactivate.");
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
