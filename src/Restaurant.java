
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Queue;
import java.util.Random;

class Restaurant {
    public SaveQueue<Order> orderSaveQueue;
    public SaveList<MenuItem> menu;
    public SaveList<Table> tableSaveList;
    public SaveStack<HistoryPayment> historyPayment;

    public Restaurant() {
        menu = new SaveList<>();
        tableSaveList = new SaveList<>();
        orderSaveQueue = new SaveQueue<>();
        historyPayment = new SaveStack<>();
        Random random = new Random();
        if (tableSaveList.getList().isEmpty()) {
            for (int i = 1; i <= 20; i++)
                tableSaveList.put(new Table("Table #" + i, random.nextInt(4, 8), false));
        }
    }

    public void setPath(String orderSaveQueuePath, String menuListPath, String tableSaveListPath, String historyPaymentPath) {
        orderSaveQueue.setPath(orderSaveQueuePath);
        menu.setPath(menuListPath);
        tableSaveList.setPath(tableSaveListPath);
        historyPayment.setPath(historyPaymentPath);
    }

    public void placeOrder(String tableName, List<MenuItem> list) {
        Table table = Table.getTable(tableName, tableSaveList);
        if (table == null) return;
        table.addMoreItems(list);
        table.setOccupied(true);
        orderSaveQueue.add(new Order(tableName, list));
        tableSaveList.save();
    }

    // reads every saved file back into objects; call setPath(...) first
    public void loadData() {
        menu.addAll(MenuItem.loadMenu(menu.getPath()));

        List<Table> saved = Table.loadTables(tableSaveList.getPath());
        if (!saved.isEmpty()) {                   // file exists -> replace the 20 default tables
            tableSaveList.getList().clear();
            tableSaveList.addAll(saved);
        }

        orderSaveQueue.addAll(Order.loadOrders(orderSaveQueue.getPath()));
        historyPayment.addAll(HistoryPayment.loadHistory(historyPayment.getPath()));
    }

    public void removeOrder(String tableName) {
        orderSaveQueue.getQueue().removeIf(o -> o.getTableName().equals(tableName));
    }

    public void checkout(String tableName, PaymentMethod payment) {
        Table table = Table.getTable(tableName, tableSaveList);
        if (table == null) return;
        // take the receipt BEFORE clearing the table
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        HistoryPayment bill = new HistoryPayment(table, payment, date);
        historyPayment.add(bill);
        appendHistory(bill);
        table.clear();
        tableSaveList.save();
        removeOrder(tableName);
    }

    // adds one receipt to the end of the history file (old receipts are kept)
    private void appendHistory(HistoryPayment bill) {
        if (historyPayment.getPath() == null) return;
        try (FileWriter writer = new FileWriter(historyPayment.getPath(), true)) {   // true = append
            writer.write(bill.getComponent() + ",\n");
        } catch (IOException e) {
            System.err.println("Failed to save history.");
        }
    }
}
