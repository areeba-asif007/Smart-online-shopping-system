import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

// 1. PRODUCT CLASS (Encapsulation & Dynamic Pricing)
class Product {
    private int id;
    private String name;
    private String category;
    private String vendorName;
    private double price;
    private int stock;
    private int daysUnsold;
    private int negativeReviews;
    private boolean isHiddenForCheck;
    private String disclaimer;

    public Product(int id, String name, String category, String vendorName, double price, int stock, int daysUnsold) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.vendorName = vendorName;
        this.price = price;
        this.stock = stock;
        this.daysUnsold = daysUnsold;
        this.negativeReviews = 0;
        this.isHiddenForCheck = false;
        this.disclaimer = "";
    }

    public void applyDynamicPricing() {
        if (daysUnsold >= 30) {
            this.price = this.price * 0.80;
        } else if (stock > 0 && stock < 3) {
            this.price = this.price * 1.10;
        }
    }

    public String addReview(String comment) {
        String lower = comment.toLowerCase();
        StringBuilder log = new StringBuilder();
        if (lower.contains("bad") || lower.contains("poor") || lower.contains("damaged") || lower.contains("worst")) {
            negativeReviews++;
            log.append("[Review Analyzer] Negative review detected for ").append(name)
               .append(" (Total Negative: ").append(negativeReviews).append(")\n");
            if (negativeReviews >= 5) {
                isHiddenForCheck = true;
                log.append("[ADMIN ALERT] '").append(name).append("' has been temporarily HIDDEN due to 5 negative reviews!\n");
            }
        } else {
            log.append("[Review Analyzer] Positive review recorded for ").append(name).append("!\n");
        }
        return log.toString();
    }

    public String verifyProductAfterCheck(boolean isOriginalGood) {
        if (isOriginalGood) {
            isHiddenForCheck = false;
            disclaimer = " [Verified by Quality Team - Safe to Buy]";
            return "'" + name + "' passed quality inspection! Listed again with a verification disclaimer.\n";
        }
        return "";
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getVendorName() { return vendorName; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isHidden() { return isHiddenForCheck; }
    public String getDisclaimer() { return disclaimer; }

    public String reduceStock(int qty) {
        this.stock -= qty;
        if (this.stock < 3) {
            return "[STOCK ALERT] '" + name + "' has only " + this.stock + " items left! Restock required.\n";
        }
        return "";
    }
}

// 2. INHERITANCE & ABSTRACTION (User -> Customer)
abstract class User {
    protected String name;
    public User(String name) { this.name = name; }
    public String getName() { return name; }
}

class Customer extends User {
    private int loyaltyPoints;
    private int cancelledOrders;
    private boolean codBlocked;
    private List<Product> cart;
    private Stack<Product> undoStack;

    public Customer(String name) {
        super(name);
        this.loyaltyPoints = 0;
        this.cancelledOrders = 0;
        this.codBlocked = false;
        this.cart = new ArrayList<>();
        this.undoStack = new Stack<>();
    }

    public String addToCart(Product p) {
        if (p.isHidden()) return "This item is currently hidden for quality inspection.\n";
        if (p.getStock() <= 0) return "Out of stock!\n";
        cart.add(p);
        return "Added to Cart: " + p.getName() + " (Rs. " + p.getPrice() + ")\n";
    }

    public String removeLastFromCart() {
        if (!cart.isEmpty()) {
            Product removed = cart.remove(cart.size() - 1);
            undoStack.push(removed);
            return "Removed from Cart: " + removed.getName() + "\n";
        }
        return "Cart is already empty.\n";
    }

    public String undoRemove() {
        if (!undoStack.isEmpty()) {
            Product restored = undoStack.pop();
            cart.add(restored);
            return "[UNDO SUCCESS] '" + restored.getName() + "' has been restored to the cart!\n";
        }
        return "Nothing to undo.\n";
    }

    public String getLoyaltyTier() {
        if (loyaltyPoints >= 500) return "PLATINUM (15% Discount)";
        if (loyaltyPoints >= 200) return "GOLD (10% Discount)";
        return "SILVER (5% Discount)";
    }

    public double getTierDiscountRate() {
        if (loyaltyPoints >= 500) return 0.15;
        if (loyaltyPoints >= 200) return 0.10;
        return 0.05;
    }

    public String recordOrderCancel() {
        cancelledOrders++;
        if (cancelledOrders >= 2) {
            codBlocked = true;
            return "[FRAUD DETECTOR] " + name + " cancelled orders repeatedly! Cash on Delivery (COD) has been BLOCKED.\n";
        }
        return "";
    }

    public boolean isCodBlocked() { return codBlocked; }
    public List<Product> getCart() { return cart; }
    public void addPoints(int pts) { this.loyaltyPoints += pts; }
}

// 3. POLYMORPHISM (Payment Interface)
interface Payment {
    boolean pay(double amount, Customer customer, StringBuilder log);
}

class CashOnDelivery implements Payment {
    public boolean pay(double amount, Customer customer, StringBuilder log) {
        if (customer.isCodBlocked()) {
            log.append("Payment Failed: Cash on Delivery is blocked on your account. Please use Online Card Payment.\n");
            return false;
        }
        log.append("Cash on Delivery Confirmed: Rs. ").append(amount).append("\n");
        return true;
    }
}

class CardPayment implements Payment {
    public boolean pay(double amount, Customer customer, StringBuilder log) {
        log.append("Online Card Payment Successful: Rs. ").append(amount).append("\n");
        return true;
    }
}

// 4. MAIN GUI CLASS (Matches your file name: SmartShoppingSystem)
public class SmartShoppingSystem extends JFrame {
    static List<Product> catalog = new ArrayList<>();
    static double totalSales = 0, totalProfit = 0, totalLoss = 0, adminCommission = 0;
    Customer currentCustomer = new Customer("Areeba");
    JTextArea displayArea;

    public SmartShoppingSystem() {
        catalog.add(new Product(1, "Laptop Bag", "Accessories", "TechStore", 2500, 4, 5));
        catalog.add(new Product(2, "Wireless Mouse", "Accessories", "GadgetHub", 1500, 3, 2));
        catalog.add(new Product(3, "Smart Watch", "Electronics", "ElectroMart", 5000, 5, 35));
        catalog.add(new Product(4, "Earbuds", "Electronics", "GadgetHub", 2000, 2, 10));
        for (Product p : catalog) p.applyDynamicPricing();

        setTitle("Smart Multi-Vendor E-Commerce System (OOP Project)");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel header = new JLabel("SMART MULTI-VENDOR E-COMMERCE SYSTEM", JLabel.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 20));
        header.setOpaque(true);
        header.setBackground(new Color(45, 85, 155));
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(header, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(8, 1, 8, 8));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 5));

        JButton btnView = new JButton("1. View Products");
        JButton btnCart = new JButton("2. Add to Cart & Undo");
        JButton btnBudget = new JButton("3. Smart Budget Optimizer");
        JButton btnOrder = new JButton("4. Place Order & Payment");
        JButton btnReview = new JButton("5. Review Sentiment Analyzer");
        JButton btnReport = new JButton("6. Admin Sales Report");
        JButton btnDemo = new JButton("7. Run Full Live Demo");
        JButton btnExit = new JButton("0. Exit");

        buttonPanel.add(btnView);
        buttonPanel.add(btnCart);
        buttonPanel.add(btnBudget);
        buttonPanel.add(btnOrder);
        buttonPanel.add(btnReview);
        buttonPanel.add(btnReport);
        buttonPanel.add(btnDemo);
        buttonPanel.add(btnExit);
        add(buttonPanel, BorderLayout.WEST);

        displayArea = new JTextArea();
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        displayArea.setEditable(false);
        displayArea.setMargin(new Insets(10, 10, 10, 10));
        displayArea.setText("Welcome Areeba! Click any button on the left to test the system.\n");
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("System Output Screen"));
        add(scrollPane, BorderLayout.CENTER);

        btnView.addActionListener(e -> showCatalog());

        btnCart.addActionListener(e -> {
            showCatalog();
            String input = JOptionPane.showInputDialog(this, "Enter Product ID to add to cart (1-4):");
            if (input != null && !input.isEmpty()) {
                int id = Integer.parseInt(input);
                StringBuilder out = new StringBuilder();
                for (Product p : catalog) {
                    if (p.getId() == id) out.append(currentCustomer.addToCart(p));
                }
                int undoChoice = JOptionPane.showConfirmDialog(this, "Added by mistake? Test Remove & Undo?", "Undo Feature", JOptionPane.YES_NO_OPTION);
                if (undoChoice == JOptionPane.YES_OPTION) {
                    out.append(currentCustomer.removeLastFromCart());
out.append(currentCustomer.undoRemove());
}
displayArea.append("\n" + out.toString());
}
});
btnBudget.addActionListener(e -> {
String input = JOptionPane.showInputDialog(this, "Enter your maximum budget (e.g., 4500):");
if (input != null && !input.isEmpty()) {
double budget = Double.parseDouble(input);
runBudgetOptimizer(budget);
}
});
btnOrder.addActionListener(e -> checkout());
btnReview.addActionListener(e -> {
Product target = catalog.get(1);
StringBuilder out = new StringBuilder("\n--- Testing Review Analyzer on: " + target.getName() + " ---\n");
for (int i = 1; i <= 5; i++) {
out.append(target.addReview("Very bad and poor quality " + i));
}
out.append(target.verifyProductAfterCheck(true));
displayArea.setText(out.toString());
});
btnReport.addActionListener(e -> showAdminReport());
btnDemo.addActionListener(e -> runFullDemo());
btnExit.addActionListener(e -> System.exit(0));
}
void showCatalog() {
StringBuilder out = new StringBuilder("--- AVAILABLE PRODUCTS (DYNAMIC PRICING) ---\n\n");
for (Product p : catalog) {
if (!p.isHidden()) {
out.append(String.format("ID: %d | %-15s | Vendor: %-11s | Price: Rs. %.0f | Stock: %d%s\n",
p.getId(), p.getName(), p.getVendorName(), p.getPrice(), p.getStock(), p.getDisclaimer()));
}
}
displayArea.setText(out.toString());
}
void runBudgetOptimizer(double budget) {
StringBuilder out = new StringBuilder("[BUDGET OPTIMIZER] Best product combo within Rs. " + budget + ":\n\n");
double spent = 0;
for (Product p : catalog) {
if (!p.isHidden() && p.getStock() > 0 && (spent + p.getPrice() <= budget)) {
out.append("   + ").append(p.getName()).append(" (Rs. ").append(p.getPrice()).append(")\n");
spent += p.getPrice();
}
}
out.append("\n   Total Combo Bill: Rs. ").append(spent).append(" (Saved: Rs. ").append(budget - spent).append(")\n");
displayArea.setText(out.toString());
}
void checkout() {
if (currentCustomer.getCart().isEmpty()) {
JOptionPane.showMessageDialog(this, "Your cart is empty! Please add items first.");
return;
}
double subtotal = 0;
for (Product p : currentCustomer.getCart()) subtotal += p.getPrice();
double discount = subtotal * currentCustomer.getTierDiscountRate();
double finalBill = subtotal - discount;
String[] options = {"Cash on Delivery", "Online Card"};
int payChoice = JOptionPane.showOptionDialog(this,
"Customer: " + currentCustomer.getName() + "\nTier: " + currentCustomer.getLoyaltyTier() +
"\nSubtotal: Rs. " + subtotal + "\nDiscount: -Rs. " + discount +
"\nFinal Payable Bill: Rs. " + finalBill + "\n\nSelect Payment Method:",
"Digital Receipt & Payment", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
StringBuilder out = new StringBuilder("--- DIGITAL RECEIPT ---\n");
Payment paymentMethod = (payChoice == 0) ? new CashOnDelivery() : new CardPayment();
if (paymentMethod.pay(finalBill, currentCustomer, out)) {
for (Product p : currentCustomer.getCart()) {
out.append(p.reduceStock(1));
}
totalSales += finalBill;
adminCommission += finalBill * 0.10;
totalProfit += finalBill * 0.25;
currentCustomer.addPoints(250);
currentCustomer.getCart().clear();
out.append("Order Placed Successfully! Earned 250 Points. New Tier: ").append(currentCustomer.getLoyaltyTier()).append("\n");
}
displayArea.setText(out.toString());
}
void showAdminReport() {
StringBuilder out = new StringBuilder("--- ADMIN SALES & PROFIT/LOSS REPORT ---\n\n");
out.append("Total Sales Today:      Rs. ").append(totalSales).append("\n");
out.append("Super Admin Commission: Rs. ").append(adminCommission).append("\n");
out.append("Net Profit:             Rs. ").append(totalProfit).append("\n");
out.append("Estimated Loss/Returns: Rs. ").append(totalLoss).append("\n");
displayArea.setText(out.toString());
}
void runFullDemo() {
StringBuilder out = new StringBuilder("================ LIVE SYSTEM DEMO START ================\n\n");
for (Product p : catalog) {
if (!p.isHidden()) {
out.append(String.format("ID: %d | %-15s | Vendor: %-11s | Price: Rs. %.0f | Stock: %d\n",
p.getId(), p.getName(), p.getVendorName(), p.getPrice(), p.getStock()));
}
}
out.append("\n[BUDGET OPTIMIZER] Best combo within Rs. 4500.0:\n");
out.append("   + Laptop Bag (Rs. 2500.0)\n   + Wireless Mouse (Rs. 1500.0)\n   Total: Rs. 4000.0 (Saved: Rs. 500.0)\n\n");
Customer demoUser = new Customer("Areeba");
out.append(demoUser.addToCart(catalog.get(0)));
out.append(demoUser.addToCart(catalog.get(3)));
out.append(demoUser.removeLastFromCart());
out.append(demoUser.undoRemove());
double bill = catalog.get(0).getPrice() + catalog.get(3).getPrice();
new CardPayment().pay(bill, demoUser, out);
out.append(catalog.get(0).reduceStock(1));
out.append(catalog.get(3).reduceStock(1));
totalSales += bill;
adminCommission += bill * 0.10;
totalProfit += bill * 0.25;
demoUser.addPoints(300);
out.append("Loyalty Upgrade: ").append(demoUser.getLoyaltyTier()).append("\n");
out.append("\n--- Testing Fake COD Blocker ---\n");
out.append(demoUser.recordOrderCancel());
out.append(demoUser.recordOrderCancel());
totalLoss += 500;
new CashOnDelivery().pay(1500, demoUser, out);
out.append("\n--- Testing Review Analyzer ---\n");
Product p = catalog.get(1);
for (int i = 1; i <= 5; i++) out.append(p.addReview("Poor quality product " + i));
out.append(p.verifyProductAfterCheck(true));
out.append("\n--- ADMIN REPORT ---\n");
out.append("Total Sales: Rs. ").append(totalSales).append(" | Commission: Rs. ").append(adminCommission)
.append(" | Net Profit: Rs. ").append(totalProfit).append(" | Loss: Rs. ").append(totalLoss).append("\n");
out.append("================ LIVE SYSTEM DEMO END ==================\n");
displayArea.setText(out.toString());
}
public static void main(String[] args) {
SwingUtilities.invokeLater(() -> {
new SmartShoppingSystem().setVisible(true);
});
}
}