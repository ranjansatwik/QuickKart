import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class QuickKart extends JFrame {
    private DBHandler dbHandler;
    private User currentUser;
    private List<CartItem> cart;
    private List<Product> products;

    public QuickKart() {
        dbHandler = new DBHandler();
        cart = new ArrayList<>();
        
        // Welcome Screen
        String userName = JOptionPane.showInputDialog(
            null, 
            "Welcome to QuickKart!\nPlease enter your name to start shopping:", 
            "Customer Login", 
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (userName == null || userName.trim().isEmpty()) {
            System.exit(0); 
        }
        
        currentUser = dbHandler.registerUser(userName);
        if (currentUser == null) {
            JOptionPane.showMessageDialog(null, "Database Error. Ensure MySQL is running.", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setTitle("QuickKart - Welcome, " + currentUser.name + "!");
        setSize(1000, 750); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Product Grid
        JPanel productPanel = new JPanel(new GridLayout(0, 4, 15, 15)); 
        productPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        productPanel.setBackground(new Color(245, 245, 245));
        
        products = dbHandler.getAllProducts();
        for (Product p : products) {
            productPanel.add(createProductCard(p));
        }

        JScrollPane scrollPane = new JScrollPane(productPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        add(scrollPane, BorderLayout.CENTER);

        // Checkout Button (Event Handling)
        JButton viewCartBtn = new JButton("View Cart & Checkout");
        viewCartBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        viewCartBtn.setBackground(Color.BLACK);
        viewCartBtn.setForeground(Color.BLACK);
        viewCartBtn.setFocusPainted(false);
        viewCartBtn.setPreferredSize(new Dimension(getWidth(), 60));
        viewCartBtn.addActionListener(e -> showCartDialog());
        
        add(viewCartBtn, BorderLayout.SOUTH);
    }

    private JPanel createProductCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        
        // Image Label
        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(150, 150));
        
        try {
            File imgFile = new File("images/" + p.imagePath);
            if (imgFile.exists()) {
                ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
                Image scaledImg = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImg));
            } else {
                imageLabel.setText("[No Image]");
                imageLabel.setForeground(Color.GRAY);
            }
        } catch (Exception ex) {
            imageLabel.setText("[Image Error]");
        }

        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 0, 5));
        infoPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel("<html><center>" + p.name + "</center></html>", SwingConstants.CENTER);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        JLabel priceLabel = new JLabel(String.format("$%.2f", p.price), SwingConstants.CENTER);
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        priceLabel.setForeground(new Color(39, 174, 96));
        
        JButton addBtn = new JButton("Add to Cart");
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(e -> {
            boolean found = false;
            for (CartItem item : cart) {
                if (item.product.id == p.id) {
                    item.quantity++;
                    found = true;
                    break;
                }
            }
            if (!found) cart.add(new CartItem(p, 1));
            JOptionPane.showMessageDialog(this, p.name + " added to cart!", "QuickKart Cart", JOptionPane.INFORMATION_MESSAGE);
        });

        infoPanel.add(nameLabel);
        infoPanel.add(priceLabel);
        infoPanel.add(addBtn);

        card.add(imageLabel, BorderLayout.CENTER);
        card.add(infoPanel, BorderLayout.SOUTH);
        
        return card;
    }

    private void showCartDialog() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!", "QuickKart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder summary = new StringBuilder("=== QUICKKART ORDER SUMMARY ===\n\n");
        double total = 0;
        for (CartItem item : cart) {
            double lineTotal = item.product.price * item.quantity;
            summary.append(String.format("- %s (x%d) : $%.2f\n", item.product.name, item.quantity, lineTotal));
            total += lineTotal;
        }
        summary.append("\nTOTAL DUE: $").append(String.format("%.2f", total)).append("\n\nConfirm Purchase?");

        int choice = JOptionPane.showConfirmDialog(this, summary.toString(), "Checkout", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            if (dbHandler.processCheckout(currentUser, cart, total)) {
                JOptionPane.showMessageDialog(this, "Order placed successfully! Thanks for using QuickKart.", "Success", JOptionPane.INFORMATION_MESSAGE);
                cart.clear(); 
            } else {
                JOptionPane.showMessageDialog(this, "Checkout failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            new QuickKart().setVisible(true);
        });
    }
}