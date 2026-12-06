package javafxfinalproject;

import java.math.BigDecimal;

interface PaymentMethod {
    String paymentMethod();
    boolean pay(BigDecimal amount);
}

class Cash implements PaymentMethod {
    BigDecimal cost, amountTendered, changeDue, remaining;
    boolean process;

    public Cash(BigDecimal cost) {
        this.cost = cost;
    }

    public void applyCost(BigDecimal amount) {
        cost = amount;
    }

    public boolean pay(BigDecimal amount) {
        amountTendered = new BigDecimal(amount.toString());
        if (amount.compareTo(cost) >= 0) {
            changeDue = amount.subtract(cost);
            amount = amount.subtract(cost);
            remaining = new BigDecimal(0);
            process = true;
            return true;
        }
        else {
            remaining = cost.subtract(amount);
            changeDue = new BigDecimal(0);
            process = false;
            return false;
        }
    }

    public String paymentMethod() {
        return "cash";
    }

    public String toString() {
        return "Payment Type - Cash"
                + "\n\tAmount Applied: $" + String.format("%.2f", cost)
                + "\n\tCash Tendered: $" + String.format("%.2f", amountTendered)
                + "\n\tChange Due: $" + String.format("%.2f", changeDue)
                + "\n\tBalance Remaining: $" + String.format("%.2f", remaining);
    }
}

class Card implements PaymentMethod {
    BigDecimal cost;
    BigDecimal tip = BigDecimal.ZERO;
    
    public Card(BigDecimal cost) {
        this.cost = cost;
    }
    
    public boolean pay(BigDecimal amount) {
        return amount.compareTo(cost) == 0;
    }

    public boolean addTip(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return false;
        tip = amount;
        return true;
    }

    public String paymentMethod() {
        return "card";
    }

    public String toString() {
        return "Payment Type - Card"
                + "\n\tAmount Applied: $" + String.format("%.2f", cost)
                + "\n\tTip Amount: $" + String.format("%.2f", tip);
    }
}