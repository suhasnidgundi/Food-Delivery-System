package gui.customer;

import models.*;
import services.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class OrderDetailsDialog extends JDialog {
    private OrderService orderService;
    private RestaurantService restaurantService;
    private int orderId;
    private JTable orderItemsTable;
    private DefaultTableModel orderItemsTableModel;

    public OrderDetailsDialog(JFrame parent, int orderId, OrderService orderService, RestaurantService restaurantService) {
        super(parent, "Order Details - Order #" + orderId, true);
        this.orderId = orderId;
        this.orderService = orderService;
        this.restaurantService = restaurantService;

        initializeComponents();
        setupLayout();
        loadOrderDetails();
    }

    private void initializeComponents() {
        setSize(600, 400);
        setLocationRelativeTo(getParent());

        String[] columns = {"Item", "Quantity", "Price", "Subtotal"};
        orderItemsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderItemsTable = new JTable(orderItemsTableModel);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(headerPanel, BorderLayout.NORTH);
        add(new JScrollPane(orderItemsTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Close");
        closeButton.setBackground(new Color(108, 117, 125));
        closeButton.setForeground(Color.WHITE);
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadOrderDetails() {
        // This would load the order details - simplified for now
        JOptionPane.showMessageDialog(this, "Order details would be displayed here.");
    }
}
