package Experiment;
import java.util.*;

class Product {
    private String code, name;
    private double price;
    private int stock;

    public Product(String code, String name, double price, int stock) {
        this.code = code; this.name = name;
        this.price = price; this.stock = stock;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }

    public void addStock(int qty) { stock += qty; }
    public boolean reduceStock(int qty) {
        if (qty > stock) return false;
        stock -= qty; return true;
    }

    public String toString() {
        return code + " | " + name + " | Price: ₹" + price + " | Stock: " + stock;
    }
}

class Customer {
    protected String id, name;
    public Customer(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
    public boolean isPremium() { return false; }
    public int getPoints() { return 0; }
    public void addPoints(int amt) {}
    public int redeemDiscount() { return 0; }
    public String toString() { return id + " | " + name + " | Regular"; }
}

class PremiumCustomer extends Customer {
    private int points;
    public PremiumCustomer(String id, String name) { super(id, name); points = 0; }
    @Override public boolean isPremium() { return true; }
    @Override public int getPoints() { return points; }
    @Override public void addPoints(int amt) { points += amt / 100; }
    @Override public int redeemDiscount() {
        if (points >= 200) {
            int redeemable = (points / 100) * 100;
            int discount = (redeemable / 100) * 10;
            points -= redeemable;
            return discount;
        }
        return 0;
    }
    @Override public String toString() {
        return id + " | " + name + " | Premium | Points: " + points;
    }
}

public class InventorySystem {
    static Scanner sc = new Scanner(System.in);
    static ArrayList<Product> products = new ArrayList<>();
    static ArrayList<Customer> customers = new ArrayList<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n1. Add Product\n2. Add Customer\n3. Make Purchase\n4. Make Sale\n5. Display Products\n6. Exit");
            int ch = sc.nextInt(); sc.nextLine();
            switch (ch) {
                case 1 -> addProduct();
                case 2 -> addCustomer();
                case 3 -> purchase();
                case 4 -> sale();
                case 5 -> products.forEach(System.out::println);
                case 6 -> { System.out.println("Bye!"); return; }
            }
        }
    }

    static void addProduct() {
        System.out.print("Code: "); String c = sc.nextLine();
        System.out.print("Name: "); String n = sc.nextLine();
        System.out.print("Price: "); double p = sc.nextDouble();
        System.out.print("Stock: "); int s = sc.nextInt(); sc.nextLine();
        products.add(new Product(c, n, p, s));
    }

    static void addCustomer() {
        System.out.print("ID: "); String id = sc.nextLine();
        System.out.print("Name: "); String n = sc.nextLine();
        System.out.print("Type (1=Regular, 2=Premium): ");
        int t = sc.nextInt(); sc.nextLine();
        if (t == 1) customers.add(new Customer(id, n));
        else customers.add(new PremiumCustomer(id, n));
    }

    static void purchase() {
        System.out.print("Enter product code: "); String c = sc.nextLine();
        for (Product p : products) {
            if (p.getCode().equals(c)) {
                System.out.print("Quantity to add: "); int q = sc.nextInt(); sc.nextLine();
                p.addStock(q);
                System.out.println("Stock updated.");
                return;
            }
        }
        System.out.println("Product not found.");
    }

    static void sale() {
        System.out.print("Customer ID: "); String id = sc.nextLine();
        Customer cust = null;
        for (Customer cu : customers) if (cu.getId().equals(id)) cust = cu;
        if (cust == null) { System.out.println("Customer not found."); return; }

        System.out.print("Product code: "); String c = sc.nextLine();
        for (Product p : products) {
            if (p.getCode().equals(c)) {
                System.out.print("Quantity: "); int q = sc.nextInt(); sc.nextLine();
                if (!p.reduceStock(q)) { System.out.println("Not enough stock!"); return; }

                double total = p.getPrice() * q;
                int discount = 0;
                if (cust.isPremium()) {
                    discount = cust.redeemDiscount();
                    cust.addPoints((int) total);
                }
                double finalAmt = total - discount;
                System.out.println("Bill: Subtotal ₹" + total + ", Discount ₹" + discount + ", Final ₹" + finalAmt);
                if (cust.isPremium())
                    System.out.println("Updated points: " + cust.getPoints());
                return;
            }
        }
        System.out.println("Product not found.");
    }
}