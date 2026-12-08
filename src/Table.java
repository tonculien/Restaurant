import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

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
            total.add(item.getCost());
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
