// Programmer: Evan Avery
// 'date'
// abstract superclass that define general attributes of a resturant's menu items

// BigDecimal is used to store accurate prices
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public abstract class MenuItem implements Savable {
    // instance variables
    private String name;
    private BigDecimal cost;
    private String type;
    protected String itemType;

    public static ArrayList<MenuItem> loadMenu(String path) {
        ArrayList<MenuItem> menu = new ArrayList<>();
        if (path == null) return menu;
        Map<String, String> fields = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.startsWith("}")) {
                    if (fields.containsKey("Item Type")) {
                        menu.add(fromFields(fields));
                    }
                    fields.clear();
                } else if (line.contains(": ")) {
                    String[] parts = line.split(": ", 2);
                    fields.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            System.err.println("Cannot read menu: " + path);
        }
        return menu;
    }

    static MenuItem fromFields(Map<String, String> fields) {
        String name = fields.get("Name");
        BigDecimal cost = new BigDecimal(fields.get("Cost"));
        String type = fields.get("Type");

        if (fields.get("Item Type").equals("Food")) {
            return new Food(name, cost, type,
                    fields.get("Flavor"),
                    Boolean.parseBoolean(fields.get("Vegetarian?")),
                    Boolean.parseBoolean(fields.get("Allergy Risk?")));
        } else {
            return new Drink(name, cost, type,
                    Boolean.parseBoolean(fields.get("Alcoholic")),
                    Boolean.parseBoolean(fields.get("Caffeinated")));
        }
    }

    // explicit constructor
    public MenuItem(String pName, BigDecimal pCost, String pType) {
        // checks that cost is a positive number
        if (pCost == null || pCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost cannot be null or negative.");
        }
        name = pName;
        cost = pCost;
        type = pType;
    }
    
    // get method for name
    public String getName() {
        return name;
    }
    
    // get method for cost
    public BigDecimal getCost() {
        return cost;
    }
    
    // get method for type
    public String getType() {
        return type;
    }
    
    // set method for name
    public void setName(String pName) {
        name = pName;
    }
    
    // set method for cost
    public void setCost(BigDecimal pCost) {
        if (pCost == null || pCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost cannot be null or negative.");
        }
        cost = pCost;
    }
    
    // set method for type
    public void setType(String pType) {
        type = pType;
    }
    
    // displays variables and their values
    @Override
    public String toString() {
        return String.format("\n%s: %s\n%s: %s\n%s: %s",
                "Name", name,
                "Cost", cost,
                "Type", type);
    }
}
