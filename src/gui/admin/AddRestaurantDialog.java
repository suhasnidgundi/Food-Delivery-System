package gui.admin;

import models.Restaurant;
import models.User;
import services.RestaurantService;
import services.UserService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AddRestaurantDialog extends JDialog {
    private RestaurantService restaurantService;
    private UserService userService;
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JTextField addressField;
    private JTextField phoneField;
    private JTextField emailField;
    private JComboBox<User> managerComboBox;
    private JButton saveButton;
    private JButton cancelButton;

    public AddRestaurantDialog(JFrame parent, RestaurantService restaurantService, UserService userService) {
        super(parent, "Add New Restaurant", true);
        this.restaurantService = restaurantService;
        this.userService = userService;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadManagers();
    }

    private void initializeComponents() {
        setSize(450, 500);
        setLocationRelativeTo(getParent());
        setResizable(false);

        nameField = new JTextField(25);
        nameField.setPreferredSize(new Dimension(250, 25));

        descriptionArea = new JTextArea(3, 25);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setPreferredSize(new Dimension(250, 60));

        addressField = new JTextField(25);
        addressField.setPreferredSize(new Dimension(250, 25));

        phoneField = new JTextField(25);
        phoneField.setPreferredSize(new Dimension(250, 25));

        emailField = new JTextField(25);
        emailField.setPreferredSize(new Dimension(250, 25));

        managerComboBox = new JComboBox<>();
        managerComboBox.setPreferredSize(new Dimension(250, 25));

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");

        saveButton.setBackground(new Color(34, 139, 34));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);

        cancelButton.setBackground(new Color(220, 20, 60));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        mainPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(addressField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        mainPanel.add(phoneField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        mainPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Manager:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        mainPanel.add(managerComboBox, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        saveButton.addActionListener(e -> saveRestaurant());
        cancelButton.addActionListener(e -> dispose());
    }

    private void loadManagers() {
        List<User> managers = userService.getUsersByRole(User.UserRole.RESTAURANT_MANAGER);
        for (User manager : managers) {
            managerComboBox.addItem(manager);
        }
    }

    private void saveRestaurant() {
        if (!validateInput()) return;

        User selectedManager = (User) managerComboBox.getSelectedItem();
        if (selectedManager == null) {
            JOptionPane.showMessageDialog(this, "Please select a manager.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Restaurant restaurant = new Restaurant(
            nameField.getText().trim(),
            addressField.getText().trim(),
            phoneField.getText().trim(),
            selectedManager.getId()
        );

        restaurant.setDescription(descriptionArea.getText().trim());
        restaurant.setEmail(emailField.getText().trim());

        if (restaurantService.createRestaurant(restaurant)) {
            JOptionPane.showMessageDialog(this, "Restaurant created successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to create restaurant.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty() ||
            addressField.getText().trim().isEmpty() ||
            phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}
