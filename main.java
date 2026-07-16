import java.util.*;

public class Main {

    static class PaymentLeg {
        String provider;
        double amount;

        PaymentLeg(String provider, double amount) {
            this.provider = provider;
            this.amount = amount;
        }
    }

    interface PaymentProvider {
        boolean charge(double amount);
    }

    interface Refundable {
        void refund(double amount);
    }

    static class Stripe implements PaymentProvider, Refundable {

        @Override
        public boolean charge(double amount) {
            System.out.println("Stripe charged ₹" + amount);

            // Simulate failure
            if (amount > 60) {
                System.out.println("Stripe Payment Failed");
                return false;
            }

            return true;
        }

        @Override
        public void refund(double amount) {
            System.out.println("Stripe refunded ₹" + amount);
        }
    }

    static class Paypal implements PaymentProvider, Refundable {

        @Override
        public boolean charge(double amount) {
            System.out.println("Paypal charged ₹" + amount);
            return true;
        }

        @Override
        public void refund(double amount) {
            System.out.println("Paypal refunded ₹" + amount);
        }
    }

    static class Wallet implements PaymentProvider {

        double balance = 50;

        @Override
        public boolean charge(double amount) {

            if (balance < amount) {
                System.out.println("Wallet Balance Low");
                return false;
            }

            balance -= amount;

            System.out.println("Wallet deducted ₹" + amount);

            return true;
        }
    }
    static PaymentProvider getProvider(String name) {

        switch (name.toLowerCase()) {

            case "stripe":
                return new Stripe();

            case "paypal":
                return new Paypal();

            case "wallet":
                return new Wallet();

            default:
                throw new RuntimeException("Invalid Provider");
        }
    }

    static boolean fraudCheck(String region) {

        System.out.println("Basic Fraud Check Passed");

        if (region.equalsIgnoreCase("EU")) {
            System.out.println("3D Secure Passed");
        }

        return true;
    }

    static void checkout(List<PaymentLeg> legs, String region) {

        if (!fraudCheck(region)) {
            return;
        }

        List<PaymentProvider> completed = new ArrayList<>();
        List<Double> amounts = new ArrayList<>();

        for (PaymentLeg leg : legs) {

            PaymentProvider provider = getProvider(leg.provider);

            boolean success = provider.charge(leg.amount);

            if (success) {

                completed.add(provider);
                amounts.add(leg.amount);

            } else {

                System.out.println("Rolling Back...");

                for (int i = 0; i < completed.size(); i++) {

                    if (completed.get(i) instanceof Refundable) {

                        ((Refundable) completed.get(i)).refund(amounts.get(i));

                    }

                }

                return;
            }
        }

        System.out.println("Order Completed Successfully");
    }

    public static void main(String[] args) {

        List<PaymentLeg> order = new ArrayList<>();

        order.add(new PaymentLeg("wallet", 30));

        order.add(new PaymentLeg("stripe", 70));

        checkout(order, "EU");

    }
}