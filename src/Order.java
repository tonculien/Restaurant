import java.util.LinkedList;
import java.util.List;

class Order {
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

    public String getTableNumber() {
        return tableName;
    }

    public void setTable_number(String name) {
        tableName = name;
    }
}
