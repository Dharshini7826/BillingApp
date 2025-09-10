package mybillingapp;

import java.time.LocalDate;
import java.util.*;

// ========== PLAN ==========
abstract class Plan {
    protected String planId;
    protected String name;
    protected double monthlyPrice;
    protected List<String> features;
    protected int trialDays;

    public Plan(String planId, String name, double monthlyPrice, List<String> features, int trialDays) {
        this.planId = planId;
        this.name = name;
        this.monthlyPrice = monthlyPrice;
        this.features = features;
        this.trialDays = trialDays;
    }

    public String getName() { return name; }
    public double getMonthlyPrice() { return monthlyPrice; }
    public List<String> getFeatures() { return features; }

    public void addFeature(String feature) {
        features.add(feature);
    }

    public void updatePrice(double newPrice) {
        this.monthlyPrice = newPrice;
    }

    public abstract double computeAmount(); // Overridden in subclasses

    public void showDetails() {
        System.out.println("Plan: " + name);
        System.out.println("Price: $" + monthlyPrice);
        System.out.println("Features: " + features);
        System.out.println("Trial Days: " + trialDays);
    }
}

class MonthlyPlan extends Plan {
    public MonthlyPlan(String planId, String name, double price, List<String> features, int trialDays) {
        super(planId, name, price, features, trialDays);
    }

    @Override
    public double computeAmount() {
        return monthlyPrice;
    }
}

class AnnualPlan extends Plan {
    public AnnualPlan(String planId, String name, double price, List<String> features, int trialDays) {
        super(planId, name, price, features, trialDays);
    }

    @Override
    public double computeAmount() {
        return monthlyPrice * 10; // 2 months free
    }
}

// ========== SUBSCRIBER ==========
class Subscriber {
    private String id;
    private String name;
    private String email;
    private Plan currentPlan;
    private String status; // TRIAL, ACTIVE, INACTIVE

    public Subscriber(String id, String name, String email, Plan currentPlan) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.currentPlan = currentPlan;
        this.status = "TRIAL";
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Plan getCurrentPlan() { return currentPlan; }
    public String getStatus() { return status; }

    public void activate() {
        this.status = "ACTIVE";
    }

    public void deactivate() {
        this.status = "INACTIVE";
    }

    public void changePlan(Plan newPlan) {
        System.out.println(name + " is changing plan to: " + newPlan.getName());
        this.currentPlan = newPlan;
        this.status = "ACTIVE";
    }

    public void showProfile() {
        System.out.println("Subscriber: " + name);
        System.out.println("Email: " + email);
        System.out.println("Plan: " + currentPlan.getName());
        System.out.println("Status: " + status);
        System.out.println("----------------------------");
    }
}

// ========== INVOICE ==========
class Invoice {
    private static int counter = 1000;
    private String invoiceNo;
    private String subscriberId;
    private double amount;
    private LocalDate dueDate;
    private String state; // PENDING, PAID, OVERDUE

    public Invoice(String subscriberId, double amount, LocalDate dueDate) {
        this.invoiceNo = "INV" + counter++;
        this.subscriberId = subscriberId;
        this.amount = amount;
        this.dueDate = dueDate;
        this.state = "PENDING";
    }

    public String getInvoiceNo() { return invoiceNo; }
    public String getState() { return state; }
    public double getAmount() { return amount; }
    public String getSubscriberId() { return subscriberId; }

    public void markPaid() {
        this.state = "PAID";
    }

    public void checkOverdue() {
        if (!state.equals("PAID") && dueDate.isBefore(LocalDate.now())) {
            state = "OVERDUE";
        }
    }

    public void showInvoice() {
        checkOverdue();
        System.out.printf("%s | Sub: %s | $%.2f | Due: %s | %s\n", invoiceNo, subscriberId, amount, dueDate, state);
    }
}

// ========== BILLING SERVICE ==========
class BillingService {
    private List<Invoice> invoices = new ArrayList<>();
    private Map<String, Subscriber> subscribers = new HashMap<>();

    public void addSubscriber(Subscriber s) {
        subscribers.put(s.getId(), s);
        System.out.println("Added subscriber: " + s.getName());
    }

    // Overloading: generateInvoice with optional proration
    public Invoice generateInvoice(String subscriberId) {
        Subscriber s = subscribers.get(subscriberId);
        double amount = s.getCurrentPlan().computeAmount();
        Invoice inv = new Invoice(subscriberId, amount, LocalDate.now().plusDays(7));
        invoices.add(inv);
        System.out.println("Generated invoice: " + inv.getInvoiceNo());
        return inv;
    }

    public Invoice generateInvoice(String subscriberId, double prorationFactor) {
        Subscriber s = subscribers.get(subscriberId);
        double amount = s.getCurrentPlan().computeAmount() * prorationFactor;
        Invoice inv = new Invoice(subscriberId, amount, LocalDate.now().plusDays(5));
        invoices.add(inv);
        System.out.println("Generated prorated invoice: " + inv.getInvoiceNo());
        return inv;
    }

    public void recordPayment(String invoiceNo) {
        for (Invoice i : invoices) {
            if (i.getInvoiceNo().equals(invoiceNo)) {
                i.markPaid();
                System.out.println("Payment recorded for: " + invoiceNo);
                return;
            }
        }
        System.out.println("Invoice not found.");
    }

    public void showAllInvoices() {
        System.out.println("----- All Invoices -----");
        for (Invoice i : invoices) {
            i.showInvoice();
        }
    }

    public void showOverdueInvoices() {
        System.out.println("----- Overdue Invoices -----");
        for (Invoice i : invoices) {
            i.checkOverdue();
            if (i.getState().equals("OVERDUE")) {
                i.showInvoice();
            }
        }
    }

    public void showRevenueReport() {
        double total = 0;
        for (Invoice i : invoices) {
            if (i.getState().equals("PAID")) total += i.getAmount();
        }
        System.out.printf("Total Revenue Collected: $%.2f\n", total);
    }
}

// ========== MAIN APP ==========
public class BillingAppMain {
    public static void main(String[] args) {
        BillingService billingService = new BillingService();

        // Create Plans
        Plan basicPlan = new MonthlyPlan("P1", "Basic", 10.0, new ArrayList<>(List.of("Email Support", "1 User")), 7);
        Plan proPlan = new AnnualPlan("P2", "Pro", 25.0, new ArrayList<>(List.of("Priority Support", "5 Users", "API Access")), 14);

        // Show plan details
        basicPlan.showDetails();
        proPlan.showDetails();

        // Create Subscribers
        Subscriber alice = new Subscriber("S1", "Alice", "alice@example.com", basicPlan);
        Subscriber bob = new Subscriber("S2", "Bob", "bob@example.com", proPlan);

        billingService.addSubscriber(alice);
        billingService.addSubscriber(bob);

        alice.activate();
        bob.activate();

        alice.showProfile();
        bob.showProfile();

        // Generate Invoices
        Invoice inv1 = billingService.generateInvoice("S1");
        Invoice inv2 = billingService.generateInvoice("S2", 0.5); // Prorated invoice

        // Change Plan
        alice.changePlan(proPlan);
        billingService.generateInvoice("S1");

        // Record Payment
        billingService.recordPayment(inv1.getInvoiceNo());

        // Show all invoices
        billingService.showAllInvoices();

        // Simulate overdue (manually backdate for demo)
        System.out.println("\n--- Simulating overdue ---");
        Invoice oldInvoice = new Invoice("S2", 50.0, LocalDate.now().minusDays(10));
        billingService.recordPayment(oldInvoice.getInvoiceNo()); // Not paid
        billingService.showOverdueInvoices();

        // Revenue
        billingService.showRevenueReport();
    }
}
