
package javafxfinalproject;

// create an interface that defines standard CRUD (Create, Read, Update, Delete) operations for any restaurant collection
// guarantees that a food list, drink list, or table list all share the exact same methods to add, remove, and retrieve items

import java.util.List;

// generic interface
public interface Manageable<T> {
    void addItem(T item);
    boolean removeItem(T item);
    List<T> getAllItems();
}