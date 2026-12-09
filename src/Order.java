import java.util.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

class Order implements Savable {
    private List<MenuItem> itemList;
    private String tableName;
    public Order(String pTableName, List<? extends MenuItem> list) {
        tableName = pTableName;
        itemList = new LinkedList<>();
        itemList.addAll(list);
    }

    public List<MenuItem> getList() {
        return itemList;
    }

    public String getTableName() {
        return tableName;
    }

    public String getComponent() {
        StringBuilder items = new StringBuilder();
        for (MenuItem item : itemList) {
            if (!items.isEmpty()) items.append(",\n");
            items.append(item.getComponent());
        }
        String body = "Table name: " + tableName + "\n"
                + "Item List: [\n" + items.toString().indent(1) + "]";
        return "{\n" + body.indent(1) + "}";
    }

    public static List<Order> loadOrders(String path) {
        List<Order> orders = new ArrayList<>();
        if (path == null) return orders;
        Map<String, String> fields = new HashMap<>();
        List<MenuItem> items = new ArrayList<>();
        String tableName = null;
        boolean inItems = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.equals("Item List: [")) {
                    tableName = fields.get("Table name");
                    fields.clear();
                    inItems = true;
                } else if (line.startsWith("]")) {
                    inItems = false;
                } else if (line.startsWith("}")) {
                    if (inItems) {
                        items.add(MenuItem.fromFields(fields));
                        fields.clear();
                    } else if (tableName != null) {
                        orders.add(new Order(tableName, items));
                        items.clear();
                        tableName = null;
                    }
                } else if (line.contains(": ")) {
                    String[] parts = line.split(": ", 2);
                    fields.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            System.err.println("Cannot read orders: " + path);
        }
        return orders;
    }

    public void setTableName(String name) {
        tableName = name;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Order)) return false;
        return tableName.equals(((Order) object).tableName);
    }

}
