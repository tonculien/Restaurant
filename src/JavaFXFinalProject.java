// there isn't much to this code but its a decent rough draft

package javafxfinalproject;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.util.ArrayList;

public class JavaFXFinalProject extends Application {
    @Override
    public void start(Stage primaryStage) {
        // 1. Load all items using your existing static method
        ArrayList<MenuItem> loadedMenu = MenuItem.loadMenu("menu.txt");

        // 2. Create bounded generic managers for Food and Drink
        MenuCategoryManager<Food> foodManager = new MenuCategoryManager<>();
        MenuCategoryManager<Drink> drinkManager = new MenuCategoryManager<>();

        for (MenuItem item : loadedMenu) {
            if (item instanceof Food) {
                foodManager.addItem((Food) item);
            } else if (item instanceof Drink) {
                drinkManager.addItem((Drink) item);
            }
        }

        // 3. Bind ObservableLists directly to JavaFX ListViews
        ListView<Food> foodListView = new ListView<>(foodManager.getAllItems());
        ListView<Drink> drinkListView = new ListView<>(drinkManager.getAllItems());

        // 4. Use the wildcard helper method on different list types
        BigDecimal foodTotal = MenuUtils.calculateSubtotal(foodManager.getAllItems());
        BigDecimal drinkTotal = MenuUtils.calculateSubtotal(drinkManager.getAllItems());
        System.out.println("Food Subtotal: $" + foodTotal);
        System.out.println("Drink Subtotal: $" + drinkTotal);

        HBox root = new HBox(15, foodListView, drinkListView);
        primaryStage.setScene(new Scene(root, 600, 400));
        primaryStage.setTitle("Restaurant Menu");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}