class HistoryPayment implements Savable{
    Table table;
    PaymentMethod payment;
    public HistoryPayment historyPayment;

    public HistoryPayment(Table table, PaymentMethod payment) {
        this.table = table;
        this.payment = payment;
    }

    public String getComponent() {
        String body = table.getComponent() + "\nPayment: " + payment;
        return "{\n" + body.indent(1) + "}";
    }

    @Override
    public String toString () {
        return table + "\n------------------" + payment;
    }
}
