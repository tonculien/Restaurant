
package javafxfinalproject;

// use an upper-bounded wildcard (? extends MenuItem) in a utility or checkout class to accept lists of any MenuItem subtype
// in Java, a List<Food> is not a subtype of List<MenuItem>
// using List<? extends MenuItem> lets a single method print receipts or calculate subtotals whether you pass it List<Food>, List<Drink>, or List<MenuItem>

import java.math.BigDecimal;
import java.util.List;

public class MenuUtils {
    // Upper-bounded wildcard accepts List<Food>, List<Drink>, or List<MenuItem>
    public static BigDecimal calculateSubtotal(List<? extends MenuItem> items) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (MenuItem item : items) {
            subtotal = subtotal.add(item.getCost());
        }
        return subtotal;
    }

    // Lower-bounded wildcard (? super T) lets you copy items from a specific list
    // (like List<Food>) into a broader list (like List<MenuItem> for a customer's order)
    public static <T extends MenuItem> void copyToOrder(List<T> source, List<? super T> destination) {
        destination.addAll(source);
    }
}