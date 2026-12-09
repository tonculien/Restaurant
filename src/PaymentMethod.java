import java.math.BigDecimal;
import java.util.Map;

interface PaymentMethod extends Savable {
    String paymentMethod();
    boolean pay(BigDecimal amount);

    // rebuilds a Cash or Card from the saved "Key: value" lines
    static PaymentMethod fromFields(Map<String, String> f) {
        BigDecimal cost = new BigDecimal(f.get("Amount Applied"));

        if (f.get("Payment Type").equals("Cash")) {
            Cash cash = new Cash(cost);
            cash.pay(new BigDecimal(f.get("Cash Tendered")));   // pay() recalculates change/remaining
            return cash;
        }
        Card card = new Card(cost);
        card.addTip(new BigDecimal(f.get("Tip Amount")));
        return card;
    }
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

    // saves only the data needed to rebuild the payment; change/remaining are recalculated by pay()
    public String getComponent() {
        String body = "Payment Type: Cash\n"
                + "Amount Applied: " + cost + "\n"
                + "Cash Tendered: " + amountTendered;
        return "{\n" + body.indent(1) + "}";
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

    public String getComponent() {
        String body = "Payment Type: Card\n"
                + "Amount Applied: " + cost + "\n"
                + "Tip Amount: " + tip;
        return "{\n" + body.indent(1) + "}";
    }

    public String toString() {
        return "Payment Type - Card"
                + "\n\tAmount Applied: $" + String.format("%.2f", cost)
                + "\n\tTip Amount: $" + String.format("%.2f", tip);
    }
}