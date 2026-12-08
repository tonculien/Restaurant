
import java.util.List;
import java.util.Queue;
import java.util.Random;

class Restaurant {
    public SaveQueue<Order> orderSaveQueue;
    public SaveList<MenuItem> menu;
    public SaveList<Table> tableSaveList;
    public SaveList<String> historyPayment;
    private final Random random;

    public Restaurant(Random random) {
        this.random = random;
        menu = new SaveList<>();
        tableSaveList = new SaveList<>();
        orderSaveQueue = new SaveQueue<>();
        historyPayment = new SaveList<>();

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

    public void loadData() {

    }

    public void checkout(String tableName, PaymentMethod payment) {
        Table table = Table.getTable(tableName, tableSaveList);
        if (table == null) return;
        String history = table.toString() + "\n----------" + payment;
        historyPayment.add(history);
        table.clear();
        tableSaveList.save();
    }
}
