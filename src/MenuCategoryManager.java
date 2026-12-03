
package javafxfinalproject;

// restricting T to MenuItem or its subclasses lets your manager safely call shared parent methods like getName() inside the class
// you can store the items in an ObservableList<T> so any ListView or TableView bound to it updates automatically

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// bounded generic class
public class MenuCategoryManager<T extends MenuItem> implements Manageable<T> {
    private final ObservableList<T> items = FXCollections.observableArrayList();

    @Override
    public void addItem(T item) {
        if (item != null) {
            items.add(item);
        }
    }

    @Override
    public boolean removeItem(T item) {
        return items.remove(item);
    }

    @Override
    public ObservableList<T> getAllItems() {
        return items;
    }

    // Uses MenuItem's getType() method because of the <T extends MenuItem> bound
    public List<T> filterByType(String targetType) {
        List<T> matches = new ArrayList<>();
        for (T item : items) {
            if (item.getType().equalsIgnoreCase(targetType)) {
                matches.add(item);
            }
        }
        return matches;
    }

    // Uses MenuItem's getCost() method directly
    public BigDecimal calculateTotalCost() {
        BigDecimal total = BigDecimal.ZERO;
        for (T item : items) {
            total = total.add(item.getCost());
        }
        return total;
    }
}