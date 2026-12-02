package com.rafin.salesmanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class Main extends JFrame {
    private final DefaultTableModel products = new DefaultTableModel(
            new String[]{"ID", "Product", "Category", "Price", "Stock"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel sales = new DefaultTableModel(
            new String[]{"Sale ID", "Product", "Quantity", "Unit Price", "Total", "Date"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable productTable = new JTable(products);
    private final JTable salesTable = new JTable(sales);
    private final JLabel productCount = new JLabel("Products: 0");
    private final JLabel stockCount = new JLabel("Units in stock: 0");
    private final JLabel revenue = new JLabel("Total revenue: 0.00");
    private final JLabel status = new JLabel("Ready");

    public Main() {
        super("Universal Sales Management Software");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);
        buildUI();
        refreshAll();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 10, 16));
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        JLabel title = new JLabel("Universal Sales Management Software");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel subtitle = new JLabel("Product inventory and sales tracking");
        subtitle.setForeground(Color.GRAY);
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 3));
        titles.setOpaque(false);
        titles.add(title); titles.add(subtitle);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshAll());
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false); header.add(titles, BorderLayout.WEST); header.add(refresh, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);
        summary.add(card(productCount)); summary.add(card(stockCount)); summary.add(card(revenue));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", productsPanel());
        tabs.addTab("Sales History", salesPanel());
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false); center.add(summary, BorderLayout.NORTH); center.add(tabs, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        status.setForeground(Color.GRAY);
        root.add(status, BorderLayout.SOUTH);
    }

    private JPanel card(JLabel label) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,229,235)),
                new EmptyBorder(16, 14, 16, 14)));
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        p.add(label); return p;
    }

    private void style(JTable table) {
        table.setRowHeight(27);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setAutoCreateRowSorter(true);
    }

    private JPanel productsPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(12, 4, 4, 4)); p.setOpaque(false);
        style(productTable);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT)); buttons.setOpaque(false);
        JButton add = new JButton("Add Product");
        JButton edit = new JButton("Edit Selected");
        JButton delete = new JButton("Delete Selected");
        JButton sell = new JButton("Record Sale");
        add.addActionListener(e -> productDialog(null));
        edit.addActionListener(e -> editProduct());
        delete.addActionListener(e -> deleteProduct());
        sell.addActionListener(e -> recordSale());
        buttons.add(add); buttons.add(edit); buttons.add(delete); buttons.add(sell);
        p.add(buttons, BorderLayout.NORTH); p.add(new JScrollPane(productTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel salesPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(12, 4, 4, 4)); p.setOpaque(false);
        style(salesTable);
        JButton refresh = new JButton("Refresh Sales");
        refresh.addActionListener(e -> loadSales());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT)); top.setOpaque(false); top.add(refresh);
        p.add(top, BorderLayout.NORTH); p.add(new JScrollPane(salesTable), BorderLayout.CENTER);
        return p;
    }

    private void productDialog(Product old) {
        JTextField name = new JTextField(old == null ? "" : old.getName(), 18);
        JTextField category = new JTextField(old == null ? "" : old.getCategory(), 18);
        JTextField price = new JTextField(old == null ? "" : old.getPrice().toPlainString(), 18);
        JTextField qty = new JTextField(old == null ? "" : String.valueOf(old.getQuantity()), 18);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Product name:")); form.add(name);
        form.add(new JLabel("Category:")); form.add(category);
        form.add(new JLabel("Price:")); form.add(price);
        form.add(new JLabel("Quantity:")); form.add(qty);
        int choice = JOptionPane.showConfirmDialog(this, form,
                old == null ? "Add Product" : "Edit Product", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;
        try {
            String n = name.getText().trim(), cat = category.getText().trim();
            BigDecimal p = new BigDecimal(price.getText().trim());
            int q = Integer.parseInt(qty.getText().trim());
            if (n.isEmpty() || cat.isEmpty() || p.signum() <= 0 || q < 0)
                throw new IllegalArgumentException("Enter a name, category, positive price and non-negative quantity.");
            String sql = old == null
                    ? "INSERT INTO products(name,category,price,quantity) VALUES(?,?,?,?)"
                    : "UPDATE products SET name=?,category=?,price=?,quantity=? WHERE id=?";
            try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, n); ps.setString(2, cat); ps.setBigDecimal(3, p); ps.setInt(4, q);
                if (old != null) ps.setInt(5, old.getId());
                ps.executeUpdate();
            }
            refreshAll(); status.setText(old == null ? "Product added." : "Product updated.");
        } catch (NumberFormatException ex) {
            error("Price must be a number and quantity must be a whole number.");
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void editProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) { error("Select a product first."); return; }
        int id = (int) products.getValueAt(productTable.convertRowIndexToModel(row), 0);
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM products WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) productDialog(new Product(rs.getInt("id"), rs.getString("name"),
                        rs.getString("category"), rs.getBigDecimal("price"), rs.getInt("quantity")));
            }
        } catch (SQLException ex) { error(ex.getMessage()); }
    }

    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) { error("Select a product first."); return; }
        int id = (int) products.getValueAt(productTable.convertRowIndexToModel(row), 0);
        if (JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate(); refreshAll(); status.setText("Product deleted.");
        } catch (SQLException ex) { error("This product has sales records and cannot be deleted."); }
    }

    private void recordSale() {
        int row = productTable.getSelectedRow();
        if (row < 0) { error("Select a product to sell."); return; }
        int modelRow = productTable.convertRowIndexToModel(row);
        int id = (int) products.getValueAt(modelRow, 0);
        String name = String.valueOf(products.getValueAt(modelRow, 1));
        int available = (int) products.getValueAt(modelRow, 4);
        if (available < 1) { error("This product is out of stock."); return; }
        String input = JOptionPane.showInputDialog(this,
                "Quantity to sell for " + name + " (Available: " + available + "):");
        if (input == null) return;
        try {
            int quantity = Integer.parseInt(input.trim());
            if (quantity <= 0 || quantity > available) {
                error("Enter a quantity between 1 and " + available + "."); return;
            }
            try (Connection c = Database.getConnection()) {
                c.setAutoCommit(false);
                try {
                    String productName; BigDecimal unitPrice; int currentStock;
                    try (PreparedStatement ps = c.prepareStatement(
                            "SELECT name,price,quantity FROM products WHERE id=? FOR UPDATE")) {
                        ps.setInt(1, id);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) throw new SQLException("Product not found.");
                            productName = rs.getString("name"); unitPrice = rs.getBigDecimal("price");
                            currentStock = rs.getInt("quantity");
                        }
                    }
                    if (quantity > currentStock) throw new SQLException("Not enough stock.");
                    BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO sales(product_id,product_name,quantity,unit_price,total_amount) VALUES(?,?,?,?,?)")) {
                        ps.setInt(1, id); ps.setString(2, productName); ps.setInt(3, quantity);
                        ps.setBigDecimal(4, unitPrice); ps.setBigDecimal(5, total); ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE products SET quantity=quantity-? WHERE id=?")) {
                        ps.setInt(1, quantity); ps.setInt(2, id); ps.executeUpdate();
                    }
                    c.commit();
                } catch (Exception ex) { c.rollback(); throw ex; }
                finally { c.setAutoCommit(true); }
            }
            refreshAll(); status.setText("Sale recorded successfully.");
        } catch (NumberFormatException ex) { error("Enter a whole number."); }
        catch (Exception ex) { error(ex.getMessage()); }
    }

    private void refreshAll() { loadProducts(); loadSales(); loadSummary(); }

    private void loadProducts() {
        products.setRowCount(0);
        try (Connection c = Database.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM products ORDER BY id DESC")) {
            while (rs.next()) products.addRow(new Object[]{rs.getInt("id"), rs.getString("name"),
                    rs.getString("category"), rs.getBigDecimal("price"), rs.getInt("quantity")});
        } catch (SQLException ex) { error(ex.getMessage()); }
    }

    private void loadSales() {
        sales.setRowCount(0);
        try (Connection c = Database.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT id,product_name,quantity,unit_price,total_amount,sale_date FROM sales ORDER BY id DESC")) {
            while (rs.next()) sales.addRow(new Object[]{rs.getInt("id"), rs.getString("product_name"),
                    rs.getInt("quantity"), rs.getBigDecimal("unit_price"), rs.getBigDecimal("total_amount"),
                    rs.getTimestamp("sale_date")});
        } catch (SQLException ex) { error(ex.getMessage()); }
    }

    private void loadSummary() {
        String sql = "SELECT (SELECT COUNT(*) FROM products) product_count,"
                + "(SELECT COALESCE(SUM(quantity),0) FROM products) stock_count,"
                + "(SELECT COALESCE(SUM(total_amount),0) FROM sales) revenue";
        try (Connection c = Database.getConnection(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) {
                productCount.setText("Products: " + rs.getInt("product_count"));
                stockCount.setText("Units in stock: " + rs.getInt("stock_count"));
                revenue.setText("Total revenue: " + rs.getBigDecimal("revenue"));
            }
        } catch (SQLException ex) { error(ex.getMessage()); }
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message == null ? "Unexpected error." : message,
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Database.initialize();
                new Main().setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Could not connect to MySQL. Check that MySQL is running and DB_USER / DB_PASSWORD are correct.\n\n"
                                + ex.getMessage(), "Database Connection Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
