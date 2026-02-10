package stock_trading_platform;

import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Stock class
class Stock {
    private String symbol;
    private String name;
    private double currentPrice;
    private List<Double> priceHistory;

    public Stock(String symbol, String name, double initialPrice) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = initialPrice;
        this.priceHistory = new ArrayList<>();
        this.priceHistory.add(initialPrice);
    }

    public void updatePrice(double newPrice) {
        this.currentPrice = newPrice;
        this.priceHistory.add(newPrice);
    }

    public double getCurrentPrice() { return currentPrice; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public List<Double> getPriceHistory() { return priceHistory; }
    
    public double getPerformance() {
        if (priceHistory.size() < 2) return 0.0;
        return ((currentPrice - priceHistory.get(0)) / priceHistory.get(0)) * 100;
    }

    @Override
    public String toString() {
        return String.format("%s (%s): $%.2f (%.2f%%)", symbol, name, currentPrice, getPerformance());
    }
}

// Transaction class
class Transaction {
    private String type; // "BUY" or "SELL"
    private Stock stock;
    private int quantity;
    private double price;
    private LocalDateTime timestamp;

    public Transaction(String type, Stock stock, int quantity, double price) {
        this.type = type;
        this.stock = stock;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format("%s %d shares of %s at $%.2f on %s", 
            type, quantity, stock.getSymbol(), price, timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }
}

// User class
class User {
    private String id;
    private String name;
    private double cash;
    private Map<Stock, Integer> portfolio;
    private List<Transaction> transactions;

    public User(String id, String name, double initialCash) {
        this.id = id;
        this.name = name;
        this.cash = initialCash;
        this.portfolio = new HashMap<>();
        this.transactions = new ArrayList<>();
    }

    public boolean buy(Stock stock, int quantity) {
        double totalCost = stock.getCurrentPrice() * quantity;
        if (cash >= totalCost) {
            cash -= totalCost;
            portfolio.put(stock, portfolio.getOrDefault(stock, 0) + quantity);
            transactions.add(new Transaction("BUY", stock, quantity, stock.getCurrentPrice()));
            return true;
        }
        return false;
    }

    public boolean sell(Stock stock, int quantity) {
        int currentShares = portfolio.getOrDefault(stock, 0);
        if (currentShares >= quantity) {
            double totalProceeds = stock.getCurrentPrice() * quantity;
            cash += totalProceeds;
            portfolio.put(stock, currentShares - quantity);
            if (portfolio.get(stock) == 0) portfolio.remove(stock);
            transactions.add(new Transaction("SELL", stock, quantity, stock.getCurrentPrice()));
            return true;
        }
        return false;
    }

    public double getPortfolioValue(List<Stock> market) {
        double value = cash;
        for (Map.Entry<Stock, Integer> entry : portfolio.entrySet()) {
            value += entry.getKey().getCurrentPrice() * entry.getValue();
        }
        return value;
    }

    public double getPerformance(List<Stock> market) {
        // Simplified: total value vs initial cash (assume initial portfolio empty)
        return ((getPortfolioValue(market) - 10000) / 10000) * 100; // Assume initial 10k
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public double getCash() { return cash; }
    public Map<Stock, Integer> getPortfolio() { return portfolio; }
    public List<Transaction> getTransactions() { return transactions; }
}

// Main TradingSystem class
public class StockTradingPlatform {
    private static List<Stock> market = new ArrayList<>();
    private static Map<String, User> users = new HashMap<>();
    private static User currentUser;
    private static Random rand = new Random();
    private static final String SAVE_FILE = "portfolio.dat";

    public static void main(String[] args) {
        initializeMarket();
        loadData();
        showMenu();
    }

    private static void initializeMarket() {
        market.add(new Stock("AAPL", "Apple Inc.", 150.0 + rand.nextDouble() * 10));
        market.add(new Stock("GOOGL", "Google", 2800.0 + rand.nextDouble() * 50));
        market.add(new Stock("MSFT", "Microsoft", 300.0 + rand.nextDouble() * 20));
        market.add(new Stock("TSLA", "Tesla", 900.0 + rand.nextDouble() * 100));
    }

    private static void showMenu() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Stock Trading Platform ===");
            if (currentUser == null) {
                System.out.println("1. Login\n2. Create User\n3. Exit");
                System.out.print("Choose: ");
                int choice = sc.nextInt();
                sc.nextLine();
                if (choice == 1) login(sc);
                else if (choice == 2) createUser(sc);
                else if (choice == 3) { saveData(); System.exit(0); }
            } else {
                System.out.println("Welcome, " + currentUser.getName() + " | Cash: $" + String.format("%.2f", currentUser.getCash()));
                System.out.println("1. View Market\n2. Buy Stock\n3. Sell Stock\n4. View Portfolio\n5. View Transactions\n6. Update Market Prices\n7. Logout\n8. Exit");
                System.out.print("Choose: ");
                int choice = sc.nextInt();
                sc.nextLine();
                switch (choice) {
                    case 1: viewMarket(); break;
                    case 2: buyStock(sc); break;
                    case 3: sellStock(sc); break;
                    case 4: viewPortfolio(); break;
                    case 5: viewTransactions(); break;
                    case 6: updateMarketPrices(); break;
                    case 7: currentUser = null; break;
                    case 8: saveData(); System.exit(0);
                }
            }
        }
    }

    private static void login(Scanner sc) {
        System.out.print("User ID: ");
        String id = sc.nextLine();
        currentUser = users.get(id);
        if (currentUser == null) System.out.println("User not found!");
    }

    private static void createUser(Scanner sc) {
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("ID: ");
        String id = sc.nextLine();
        User user = new User(id, name, 10000.0);
        users.put(id, user);
        currentUser = user;
        System.out.println("User created!");
    }

    private static void viewMarket() {
        System.out.println("\nMarket Data:");
        for (int i = 0; i < market.size(); i++) {
            System.out.println((i+1) + ". " + market.get(i));
        }
    }

    private static void buyStock(Scanner sc) {
        viewMarket();
        System.out.print("Stock number: ");
        int idx = sc.nextInt() - 1;
        System.out.print("Quantity: ");
        int qty = sc.nextInt();
        if (currentUser.buy(market.get(idx), qty)) {
            System.out.println("Buy successful!");
        } else {
            System.out.println("Insufficient cash!");
        }
    }

    private static void sellStock(Scanner sc) {
        viewPortfolio();
        System.out.print("Stock symbol: ");
        sc.nextLine(); // consume newline
        String sym = sc.nextLine().toUpperCase();
        System.out.print("Quantity: ");
        int qty = sc.nextInt();
        for (Stock s : currentUser.getPortfolio().keySet()) {
            if (s.getSymbol().equals(sym)) {
                if (currentUser.sell(s, qty)) {
                    System.out.println("Sell successful!");
                } else {
                    System.out.println("Insufficient shares!");
                }
                return;
            }
        }
        System.out.println("Stock not found in portfolio!");
    }

    private static void viewPortfolio() {
        System.out.println("\nPortfolio:");
        double totalValue = currentUser.getCash();
        System.out.println("Cash: $" + String.format("%.2f", currentUser.getCash()));
        for (Map.Entry<Stock, Integer> entry : currentUser.getPortfolio().entrySet()) {
            double value = entry.getKey().getCurrentPrice() * entry.getValue();
            totalValue += value;
            System.out.println(entry.getKey().getSymbol() + ": " + entry.getValue() + " shares ($" + 
                String.format("%.2f", value) + ")");
        }
        System.out.println("Total Value: $" + String.format("%.2f", totalValue) + 
            " (Performance: " + String.format("%.2f%%)", currentUser.getPerformance(market)));
    }

    private static void viewTransactions() {
        System.out.println("\nRecent Transactions:");
        for (Transaction t : currentUser.getTransactions()) {
            System.out.println(t);
        }
    }

    private static void updateMarketPrices() {
        for (Stock s : market) {
            double change = (rand.nextDouble() - 0.5) * 20; // +/- 10
            s.updatePrice(s.getCurrentPrice() + change);
        }
        System.out.println("Market prices updated!");
    }

    private static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(market);
            oos.writeObject(users);
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadData() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            market = (List<Stock>) ois.readObject();
            users = (Map<String, User>) ois.readObject();
        } catch (Exception e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }
}
