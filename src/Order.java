import java.util.LinkedList;
import java.util.List;

class Order {
    private List<MenuItem> itemList;
    private int table_number;
    public Order(int pTable_number, List<? extends MenuItem> list) {
        table_number = pTable_number;
        itemList = new LinkedList<>();
        itemList.addAll(list);
    }

    public List<MenuItem> getList() {
        return itemList;
    }

    public int getTableNumber() {
        return table_number;
    }

    public void setTable_number(int number) {
        table_number = number;
    }
}
