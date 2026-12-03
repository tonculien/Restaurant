import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Table {
    private List <MenuItem> itemList = new ArrayList<>();
    private int tableNumber, seats;
    private boolean isOccupied;

    public Table(int number, int seats, boolean isOccupied) {
        tableNumber = number;
        this.seats = seats;
        this.isOccupied = isOccupied;
    }

    public int getTableNumber() { return tableNumber; }
    public int getSeats() { return seats; }
    public boolean isOccupied() { return isOccupied; }
    public void setOccupied(boolean occupied) { isOccupied = occupied; }

    public void order(List<MenuItem> orderList) {
        itemList = orderList;
    }

    public void addOrder(Order ord) {
        if (ord == null || ord.getList().isEmpty()) return;
        itemList.addAll(ord.getList());
    }

    public void addMoreItems(List<? extends MenuItem> orderlist) {
        itemList.addAll(orderlist);
    }

    public List<MenuItem> getOrderList() {
        return itemList;
    }

    public BigDecimal cost() {
        BigDecimal total = new BigDecimal(0);
        for (MenuItem item: itemList) {
            total.add(item.getCost());
        }
        return total;
    }



    @Override
    public String toString() {
        String str = "";
        for (MenuItem item: itemList) {
            str += item + "\n";
        }
        return "Table number: " + tableNumber + "\n" + str;
    }

    public boolean equals(Object o) {
        if (!(o instanceof Table)) return false;
        return ((Table) o).tableNumber == tableNumber;
    }
}
