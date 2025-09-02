package gui.restaurant;

import models.MenuItem;
import services.MenuItemService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class EditMenuItemDialog extends JDialog {
    private MenuItemService menuItemService;
    private MenuItem menuItem;
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JTextField priceField;
    private JTextField categoryField;
    private JCheckBox availableCheckBox;
    private JButton saveButton;
    private JButton cancelButton;

    public EditMenuItemDialog(JFrame parent, MenuItemService menuItemService, MenuItem menuItem) {
        super(parent, "Edit Menu Item", true);
        this.menuItemService = menuItemService;
        this.menuItem = menuItem;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        populateFields();
    }

    private void initializeComponents() {
        setSize(400, 400);
        setLocationRelativeTo(getParent());
        setResizable(false);

        nameField = new JTextField(20);
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        priceField = new JTextField(20);
        categoryField = new JTextField(20);
        availableCheckBox = new JCheckBox("Available");

        saveButton = new JButton("Save Changes");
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
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Price ($):"), gbc);
        gbc.gridx = 1;
        mainPanel.add(priceField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(availableCheckBox, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        saveButton.addActionListener(e -> saveChanges());
        cancelButton.addActionListener(e -> dispose());
    }

    private void populateFields() {
        nameField.setText(menuItem.getName());
        descriptionArea.setText(menuItem.getDescription());
        priceField.setText(menuItem.getPrice().toString());
        categoryField.setText(menuItem.getCategory());
        availableCheckBox.setSelected(menuItem.isAvailable());
    }

    private void saveChanges() {
        if (!validateInput()) return;

        try {
            menuItem.setName(nameField.getText().trim());
            menuItem.setDescription(descriptionArea.getText().trim());
            menuItem.setPrice(new BigDecimal(priceField.getText().trim()));
            menuItem.setCategory(categoryField.getText().trim());
            menuItem.setAvailable(availableCheckBox.isSelected());

            if (menuItemService.updateMenuItem(menuItem)) {
                JOptionPane.showMessageDialog(this, "Menu item updated successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update menu item.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid price.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty() ||
            priceField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}
