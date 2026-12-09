import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Table implements Savable {
    private SaveList <MenuItem> itemList = new SaveList<>();
    private int seats;
    private boolean isOccupied;
    private String name;

    public Table(String tableName, int seats, boolean isOccupied) {
        name = tableName;
        this.seats = seats;
        this.isOccupied = isOccupied;
    }

    public static List<Table> loadTables(String path) {
        List<Table> tables = new ArrayList<>();
        if (path == null) return tables;
        Map<String, String> fields = new HashMap<>();
        List<MenuItem> items = new ArrayList<>();
        Table current = null;
        boolean inItems = false;                     // true = currently reading the item list

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.equals("Item List: [")) {          // table info finished → create Table
                    current = new Table(fields.get("Table number"),
                            Integer.parseInt(fields.get("Seats")),
                            Boolean.parseBoolean(fields.get("Occupied")));
                    fields.clear();
                    inItems = true;
                } else if (line.startsWith("]")) {          // item list finished
                    assert current != null;
                    current.addMoreItems(items);
                    items.clear();
                    inItems = false;
                } else if (line.startsWith("}")) {
                    if (inItems) {                          // end of one item
                        items.add(MenuItem.fromFields(fields));
                        fields.clear();
                    } else if (current != null) {           // end of the table
                        tables.add(current);
                        current = null;
                    }
                } else if (line.contains(": ")) {
                    String[] parts = line.split(": ", 2);
                    fields.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            System.err.println("Cannot read tables: " + path);
        }
        return tables;
    }

    public String getTableName() { return name; }
    public int getSeats() { return seats; }
    public boolean isOccupied() { return isOccupied; }
    public void setOccupied(boolean occupied) { isOccupied = occupied; }


    public void addOrder(Order ord) {
        if (ord == null || ord.getList().isEmpty()) return;
        itemList.addAll(ord.getList());
    }

    public void addMoreItems(List<? extends MenuItem> orderlist) {
        for (MenuItem item: orderlist) itemList.add(item);
    }

    public List<MenuItem> getOrderList() {
        return itemList.getList();
    }

    public BigDecimal cost() {
        BigDecimal total = new BigDecimal(0);
        for (MenuItem item: itemList.getList()) {
            total = total.add(item.getCost());
        }
        return total;
    }

    public String getComponent() {
        String body = toString() + "\n" + "Item List: [\n" + itemList.dataToSave().indent(1) + "]";
        return "{\n" + body.indent(1) + "}";
    }

    public static Table getTable(String name, SaveList<Table> tableSaveList) {
        for (Table t : tableSaveList.getList())
            if (t.getTableName().equals(name)) return t;
        return null;
    }

    @Override
    public String toString() {
        return "Table number: " + name +
                "\nSeats: " + seats +
                "\nOccupied: " + isOccupied;
    }

    public boolean equals(Object o) {
        if (!(o instanceof Table)) return false;
        return ((Table) o).name.equals(name);
    }

    public void clear() {
        itemList.getList().clear();
        isOccupied = false;
    }
}
