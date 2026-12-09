import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// a payment record: a receipt (bill) for people to read, and a component for saving
// keeps only String snapshots, so later changes to the Table do not affect the history
class HistoryPayment implements Savable{
    private String bill;
    private String component;

    public HistoryPayment(Table table, PaymentMethod payment, String date) {
        String body = "Date: " + date + "\n"
                + "Table: " + table.getComponent() + "\n"
                + "Payment Method: " + payment.getComponent();
        component = "{\n" + body.indent(1) + "}";

        // ---- bill: receipt layout ----
        String thin  = "-".repeat(32) + "\n";
        String thick = "=".repeat(32) + "\n";

        StringBuilder sb = new StringBuilder();
        sb.append(thick);
        sb.append("            RECEIPT\n");
        sb.append("Table: ").append(table.getTableName()).append("\n");
        sb.append("Date:  ").append(date).append("\n");
        sb.append(thin);

        for (MenuItem item : table.getOrderList()) {
            sb.append(String.format("%-22s $%8.2f\n", item.getName(), item.getCost()));
        }

        sb.append(thin);
        sb.append(String.format("%-22s $%8.2f\n", "TOTAL", table.cost()));
        sb.append(thin);
        sb.append(payment.toString().replace("\t", "  ")).append("\n");
        sb.append(thick);

        bill = sb.toString();
    }

    public String getComponent() {
        return component;
    }

    public String getBill() {
        return bill;
    }

    @Override
    public String toString () {
        return bill;
    }

    // reads the history file (getComponent format) back into HistoryPayment objects
    public static List<HistoryPayment> loadHistory(String path) {
        List<HistoryPayment> history = new ArrayList<>();
        if (path == null) return history;

        Map<String, String> fields = new HashMap<>();
        List<MenuItem> items = new ArrayList<>();
        String date = null;
        Table table = null;
        PaymentMethod payment = null;
        String section = "";            // "", "table", "items", "payment"

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.equals("Table: {")) {                    // start of table block
                    date = fields.get("Date");
                    fields.clear();
                    section = "table";
                } else if (line.equals("Item List: [")) {         // table info done -> create Table
                    table = new Table(fields.get("Table number"),
                            Integer.parseInt(fields.get("Seats")),
                            Boolean.parseBoolean(fields.get("Occupied")));
                    fields.clear();
                    section = "items";
                } else if (line.startsWith("]")) {                // item list done
                    table.addMoreItems(items);
                    items.clear();
                    section = "table";
                } else if (line.equals("Payment Method: {")) {    // start of payment block
                    section = "payment";
                } else if (line.startsWith("}")) {
                    if (section.equals("items")) {                // end of one item
                        items.add(MenuItem.fromFields(fields));
                        fields.clear();
                    } else if (section.equals("table")) {         // end of table block
                        section = "";
                    } else if (section.equals("payment")) {       // end of payment block
                        payment = PaymentMethod.fromFields(fields);
                        fields.clear();
                        section = "";
                    } else if (table != null && payment != null) { // end of one record
                        history.add(new HistoryPayment(table, payment, date));
                        table = null;
                        payment = null;
                    }
                } else if (line.contains(": ")) {
                    String[] parts = line.split(": ", 2);
                    fields.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            System.err.println("Cannot read history: " + path);
        }
        return history;
    }
}
