package AD;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class User {
    // ≥4 variables
    protected int userId;
    protected String name;
    protected String email;
    protected double rating;
    protected String role; // "Seller" or "Buyer"

    // Constructor
    public User(int userId, String name, String email, double rating, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.rating = rating;
        this.role = role;
    }

    // ≥5 methods
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public double getRating() { return rating; }
    public String getRole() { return role; }
    public void setRating(double rating) { this.rating = rating; }

    public void display() {
        System.out.println(role + " - " + name + " (" + email + "), Rating: " + rating);
    }

    public double fees(double price) { // default platform fee
        return price * 0.05;
    }

    public void updateName(String newName) { this.name = newName; }
}

class VerifiedSeller extends User {
    // ≥4 variables (own fields, not counting inherited)
    private double verificationFee;
    private int maxActiveListings;
    private double extraDiscountRate; // hypothetical perk
    private LocalDate sellerSince;

    public VerifiedSeller(int userId, String name, String email, double rating,
                          double verificationFee, int maxActiveListings, double extraDiscountRate, LocalDate since) {
        super(userId, name, email, rating, "Seller");
        this.verificationFee = verificationFee;
        this.maxActiveListings = maxActiveListings;
        this.extraDiscountRate = extraDiscountRate;
        this.sellerSince = since;
    }

    // Overriding
    @Override
    public void display() {
        System.out.println("Verified Seller - " + name + " (" + email + "), Rating: " + rating +
                ", Since: " + sellerSince + ", MaxListings: " + maxActiveListings);
    }

    @Override
    public double fees(double price) {
        // Lower percentage + fixed verification fee charged per sale
        double base = price * 0.03 + verificationFee;
        // Apply perk: small discount on fee based on rating and extraDiscountRate
        double discount = base * (extraDiscountRate / 100.0);
        return Math.max(0, base - discount);
    }

    // extra methods to meet ≥5
    public double getVerificationFee() { return verificationFee; }
    public void setVerificationFee(double verificationFee) { this.verificationFee = verificationFee; }
    public int getMaxActiveListings() { return maxActiveListings; }
    public void setMaxActiveListings(int maxActiveListings) { this.maxActiveListings = maxActiveListings; }
    public double getExtraDiscountRate() { return extraDiscountRate; }
    public void setExtraDiscountRate(double extraDiscountRate) { this.extraDiscountRate = extraDiscountRate; }
    public LocalDate getSellerSince() { return sellerSince; }
    public boolean withinListingLimit(int currentActive) { return currentActive < maxActiveListings; }
}

class Item {
    // ≥4 variables
    private int itemId;
    private String title;
    private String description;
    private double basePrice;
    private User seller;
    private String state; // "Open" or "Closed"
    private LocalDateTime createdAt;

    // Constructor
    public Item(int itemId, String title, String description, double basePrice, User seller) {
        this.itemId = itemId;
        this.title = title;
        this.description = description;
        this.basePrice = basePrice;
        this.seller = seller;
        this.state = "Open";
        this.createdAt = LocalDateTime.now();
    }

    // ≥5 methods
    public int getItemId() { return itemId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getBasePrice() { return basePrice; }
    public User getSeller() { return seller; }
    public String getState() { return state; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public boolean isOpen() { return "Open".equals(state); }
    public void openAuction() { this.state = "Open"; }
    public void closeAuction() { this.state = "Closed"; }

    public void displayItem() {
        System.out.println("Item " + itemId + ": " + title +
                " | Base: " + basePrice +
                " | Seller: " + seller.getName() +
                " | State: " + state +
                " | Created: " + createdAt);
    }
}


class Bid {
    // ≥4 variables
    private int bidId;
    private int itemId;
    private User bidder;
    private double amount;
    private LocalDateTime time;

    // Constructor
    public Bid(int bidId, int itemId, User bidder, double amount) {
        this.bidId = bidId;
        this.itemId = itemId;
        this.bidder = bidder;
        this.amount = amount;
        this.time = LocalDateTime.now();
    }

    // ≥5 methods
    public int getBidId() { return bidId; }
    public int getItemId() { return itemId; }
    public User getBidder() { return bidder; }
    public double getAmount() { return amount; }
    public LocalDateTime getTime() { return time; }

    public void displayBid() {
        System.out.println("Bid " + bidId + ": " + bidder.getName() + " bid " + amount + " at " + time);
    }

    // Encapsulated safe update (if you ever need to adjust)
    public void updateAmount(double newAmount) {
        if (newAmount > amount) {
            this.amount = newAmount;
        }
    }
}


class AuctionService {
    // ≥4 variables
    private final List<Item> items = new ArrayList<>();
    private final List<Bid> bids = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private final List<String> invoices = new ArrayList<>();

    // Extra state for summaries
    private final Map<Integer, Double> sellerEarnings = new HashMap<>(); // sellerId -> earnings
    private final Map<Integer, List<String>> buyerPurchases = new HashMap<>(); // buyerId -> list of item titles

    // Static counters (example utility)
    private static int nextBidId = 1000;

    // Methods (many; ≥5 easily met)

    // Encapsulation: return read-only view
    public List<Item> getItemsView() { return Collections.unmodifiableList(items); }
    public List<Bid> getBidsView() { return Collections.unmodifiableList(bids); }

    public void registerUser(User u) {
        users.add(u);
        System.out.println("Registered: " + u.getName() + " (" + u.getRole() + ")");
    }

    public void listItem(Item item) {
        
        if (item.getSeller() instanceof VerifiedSeller vs) {
            long active = items.stream()
                    .filter(i -> i.getSeller().getUserId() == vs.getUserId() && i.isOpen())
                    .count();
            if (!vs.withinListingLimit((int) active)) {
                System.out.println("Cannot list item: listing limit exceeded for " + vs.getName());
                return;
            }
        }
        items.add(item);
        System.out.println("Item listed: " + item.getTitle());
    }

    // Helper: current highest bid for an item
    private double currentHighest(int itemId) {
        return bids.stream()
                .filter(b -> b.getItemId() == itemId)
                .mapToDouble(Bid::getAmount)
                .max().orElse(0.0);
    }

    // Overloading #1: simple bid
    public boolean placeBid(Item item, User bidder, double amount) {
        if (!item.isOpen()) {
            System.out.println("Bid rejected: auction closed.");
            return false;
        }
        if (amount < item.getBasePrice()) {
            System.out.println("Bid rejected: below base price.");
            return false;
        }
        double highest = currentHighest(item.getItemId());
        if (amount <= highest) {
            System.out.println("Bid rejected: must exceed current highest (" + highest + ").");
            return false;
        }
        Bid bid = new Bid(nextBidId++, item.getItemId(), bidder, amount);
        bids.add(bid);
        System.out.println(bidder.getName() + " placed bid of " + amount + " on " + item.getTitle());
        return true;
    }

    // Overloading #2: autobid with max cap
    public boolean placeBid(Item item, User bidder, double amount, double maxAutoBid) {
        double highest = Math.max(currentHighest(item.getItemId()), item.getBasePrice());
        double target = Math.min(maxAutoBid, Math.max(amount, highest + 1));
        return placeBid(item, bidder, target);
    }

    public void closeAuction(Item item) {
        item.closeAuction();
        System.out.println("Auction closed for: " + item.getTitle());
    }

    public User getWinner(Item item) {
        return bids.stream()
                .filter(b -> b.getItemId() == item.getItemId())
                .max(Comparator.comparingDouble(Bid::getAmount).thenComparing(Bid::getTime))
                .map(Bid::getBidder)
                .orElse(null);
    }

    public double getWinningAmount(Item item) {
        return bids.stream()
                .filter(b -> b.getItemId() == item.getItemId())
                .mapToDouble(Bid::getAmount)
                .max().orElse(0.0);
    }

    public String generateInvoice(Item item) {
        User winner = getWinner(item);
        if (winner == null) {
            String inv = "[Invoice] Item: " + item.getTitle() + " | No bids | Seller: " + item.getSeller().getName();
            invoices.add(inv);
            System.out.println(inv);
            return inv;
        }
        double winningBid = getWinningAmount(item);
        double fee = item.getSeller().fees(winningBid); // polymorphism: may call VerifiedSeller.fees
        double sellerTake = Math.max(0, winningBid - fee);

        // Update summaries
        sellerEarnings.merge(item.getSeller().getUserId(), sellerTake, Double::sum);
        buyerPurchases.computeIfAbsent(winner.getUserId(), k -> new ArrayList<>()).add(item.getTitle());

        String inv = "[Invoice] Item: " + item.getTitle() +
                " | Winner: " + winner.getName() +
                " | Final: " + winningBid +
                " | Fee: " + fee +
                " | Seller Earnings: " + sellerTake;
        invoices.add(inv);
        System.out.println(inv);
        return inv;
    }

    public void printSellerEarnings() {
        System.out.println("\n--- Seller Earnings Summary ---");
        for (Map.Entry<Integer, Double> e : sellerEarnings.entrySet()) {
            int sid = e.getKey();
            String sName = users.stream().filter(u -> u.getUserId() == sid).findFirst().map(User::getName).orElse("Seller#" + sid);
            System.out.println(sName + " : " + e.getValue());
        }
    }

    public void printBuyerPurchases() {
        System.out.println("\n--- Buyer Purchase Summary ---");
        for (Map.Entry<Integer, List<String>> e : buyerPurchases.entrySet()) {
            int bid = e.getKey();
            String bName = users.stream().filter(u -> u.getUserId() == bid).findFirst().map(User::getName).orElse("Buyer#" + bid);
            System.out.println(bName + " bought: " + e.getValue());
        }
    }

    public List<String> getInvoices() { return Collections.unmodifiableList(invoices); }
    public List<Bid> getBidsForItem(Item item) {
        List<Bid> res = new ArrayList<>();
        for (Bid b : bids) if (b.getItemId() == item.getItemId()) res.add(b);
        return res;
    }
}

public class AuctionAppMain {
    public static void main(String[] args) {
        AuctionService service = new AuctionService();

        // Register Users
        User buyer1 = new User(1, "Charlie", "charlie@mail.com", 4.5, "Buyer");
        User buyer2 = new User(2, "Diana", "diana@mail.com", 4.2, "Buyer");
        VerifiedSeller seller1 = new VerifiedSeller(3, "Alice", "alice@mail.com", 4.8,
                50.0, 5, 10.0, LocalDate.of(2022, 1, 10));
        VerifiedSeller seller2 = new VerifiedSeller(4, "Bob", "bob@mail.com", 4.9,
                50.0, 3, 5.0, LocalDate.of(2021, 6, 1));

        service.registerUser(buyer1);
        service.registerUser(buyer2);
        service.registerUser(seller1);
        service.registerUser(seller2);

        // List Items
        Item item1 = new Item(101, "Gaming Laptop", "RTX 4060, 16GB RAM", 20000, seller1);
        Item item2 = new Item(102, "Smartphone", "AMOLED, 128GB", 10000, seller2);
        service.listItem(item1);
        service.listItem(item2);

        item1.displayItem();
        item2.displayItem();

        // Place Bids (Overloading)
        service.placeBid(item1, buyer1, 22000);
        service.placeBid(item1, buyer2, 23000, 25000); // overloaded: autobid cap
        service.placeBid(item2, buyer1, 12000);

        // Close & Invoice
        service.closeAuction(item1);
        service.closeAuction(item2);

        service.generateInvoice(item1);
        service.generateInvoice(item2);

        // Polymorphism: store verified seller as User and call overridden display()
        User poly = seller1;
        poly.display();

        // Summaries
        service.printSellerEarnings();
        service.printBuyerPurchases();
    }
}

