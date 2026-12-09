// currently simulates a restaurant (table picking, ordering, menu selection, payment)
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TextInputDialog;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

// extend Application for basic JavaFX functions
public class MainTableOrderWindow extends Application {

    // create the main stage (window) and the 4 scenes to switch between
    private Stage window;
    private Scene mainScene;
    private Scene pickerScene;
    private Scene restaurantMenuScene;
    private Scene payScene;

    // queue made for tracking the tables that currently have an order
    private final Queue<String> activeTableQueue = new LinkedList<>();
    // links the occupied table name with the menu items it ordered
    private final Map<String, LinkedList<MenuItem>> tableOrders = new HashMap<>();

    // 2-column tables: former shows active tables on mainScene, the latter shows all 20 tables on pickerScene
    private TableView<String[]> mainTableList;
    private TableView<String[]> pickerTableList;
    // remembers which table the user recently selected
    private String selectedTable;

    // payScene controls stored as fields, dynamically updates to the information of the order for the specific table
    private ListView<MenuItem> orderedItems;
    private Label totalLabel;
    private Button payBtn;
    private Button cashBtn;
    private Button cardBtn;

    // restaurantMenuScene controls and data shared between its buttons
    private ListView<Food> foodListView;
    private ListView<Drink> drinkListView;
    // visual ListView displaying items the customer has added so far
    private ListView<MenuItem> currentOrderListView;
    // backend LinkedList storing the active order in insertion order (supports fast removeLast() for Undo)
    private final LinkedList<MenuItem> currentOrderList = new LinkedList<>();
    // archive list holding copies of all confirmed orders across the session
    private final ArrayList<LinkedList<MenuItem>> completedOrders = new ArrayList<>();


    private final Restaurant restaurant = new Restaurant();

    private static final String DATA_FOLDER = "src/data/";
    private static final String ORDER_FILE   = DATA_FOLDER + "orders.txt";
    private static final String MENU_FILE    = DATA_FOLDER + "menu.txt";
    private static final String TABLE_FILE   = DATA_FOLDER + "tables.txt";
    private static final String HISTORY_FILE = DATA_FOLDER + "history-payment.txt";


    private void ensureDataFiles() {
        File folder = new File(DATA_FOLDER);
        if (!folder.exists()) folder.mkdirs();

        String[] files = {ORDER_FILE, MENU_FILE, TABLE_FILE, HISTORY_FILE};
        for (String path : files) {
            File file = new File(path);
            try {
                if (!file.exists()) file.createNewFile();      // empty file
            } catch (IOException e) {
                System.err.println("Cannot create " + path);
            }
        }
    }

    private void initData() {
        ensureDataFiles();

        restaurant.setPath(ORDER_FILE, MENU_FILE, TABLE_FILE, HISTORY_FILE);
        restaurant.loadData();

        for (Table t : restaurant.tableSaveList.getList()) {
            if (t.isOccupied()) {
                activeTableQueue.offer(t.getTableName());
                tableOrders.put(t.getTableName(), new LinkedList<>(t.getOrderList()));
            }
        }
    }


    @Override
    public void start(Stage primaryStage) {

        // set the stage and the application window title
        window = primaryStage;
        window.setTitle("Restaurant");

        initData();

        mainScene = buildMainScene();
        pickerScene = buildPickerScene();
        payScene = buildPayScene();
        restaurantMenuScene = buildMenuScene();
        refreshMainTableFromQueue();

        // set the starting screen of the application to mainScene
        window.setScene(mainScene);
        // make the 'window' stage visible on the user's screen
        window.show();
    }

    //------------- MAIN SCENE --------------\\
    private Scene buildMainScene() {
        // uses createTwoColumnTable to create the 2-column table set on displaying the tables that currently have orders (determined by inputting false into the method)
        mainTableList = createTwoColumnTable(false);

        BorderPane layout1 = new BorderPane();

        // clicking 'Order' takes you to the pickerScene and updates the 2-column table, disabling any occupied tables
        Button addTableBtn = new Button ("Order");
        addTableBtn.setOnAction(e -> {
            pickerTableList.refresh();
            window.setScene(pickerScene);
        });

        // put 'Order' button in desired position (on the left, taking up 50% of the space)
        VBox leftPanel = new VBox(10, addTableBtn);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.prefWidthProperty().bind(layout1.widthProperty().multiply(0.5));
        layout1.setLeft(leftPanel);

        // center mainTableList into its desired position (on the right, taking up 50% of the space)
        mainTableList.prefWidthProperty().bind(layout1.widthProperty().multiply(0.5));
        layout1.setRight(mainTableList);

        // create the mainScene
        return new Scene(layout1, 500, 350);
    }

    //------------- TABLE PICKER SCENE --------------\\
    private Scene buildPickerScene() {
        // uses createTwoColumnTable to create the 2-column table set on displaying all 20 tables to choose from (determined by inputting true into the method)
        pickerTableList = createTwoColumnTable(true);

        // populate 10 rows of 2-element String arrays, separated by odd/even numbers
//        pickerTableList.getItems().addAll(
//            new String[]{"Table #1", "Table #2"},
//            new String[]{"Table #3", "Table #4"},
//            new String[]{"Table #5", "Table #6"},
//            new String[]{"Table #7", "Table #8"},
//            new String[]{"Table #9", "Table #10"},
//            new String[]{"Table #11", "Table #12"},
//            new String[]{"Table #13", "Table #14"},
//            new String[]{"Table #15", "Table #16"},
//            new String[]{"Table #17", "Table #18"},
//            new String[]{"Table #19", "Table #20"}
//        );

        List<Table> tables = restaurant.tableSaveList.getList();
        for (int i = 0; i < tables.size(); i += 2) {
            String left  = tables.get(i).getTableName();
            String right = (i + 1 < tables.size()) ? tables.get(i + 1).getTableName() : "";
            pickerTableList.getItems().add(new String[]{left, right});
        }

        // button to return to mainScene without selecting a table
        Button backBtn = new Button ("Back");
        backBtn.setOnAction(e -> window.setScene(mainScene));

        // center 20-table grid and center the 'Back' button at the bottom
        BorderPane layout2 = new BorderPane();
        layout2.setCenter(pickerTableList);
        layout2.setBottom(backBtn);
        BorderPane.setAlignment(backBtn, Pos.CENTER);

        // create the pickerScene
        return new Scene(layout2, 550, 380);
    }

    //------------- PAY SCENE --------------\\
    private Scene buildPayScene() {
        BorderPane layout3 = new BorderPane();

        // label above the ListView
        Label billLabel = new Label("Bill");
        billLabel.setFont(new Font("Arial", 20));

        // displays the selected table's ordered MenuItems and calculated total
        orderedItems = new ListView<>();
        totalLabel = new Label("Total: $0.00");
        totalLabel.setFont(new Font("Arial", 16));

        // buttons for navigation and payment
        Button backBtn2 = new Button ("Back");
        payBtn = new Button ("Pay");
        cashBtn = new Button ("Cash?");
        cardBtn = new Button ("Card?");

        // hide 'Cash?' and 'Card?' at first, setManaged(false) ensures they take up no layout space while hidden
        cashBtn.setVisible(false);
        cashBtn.setManaged(false);
        cardBtn.setVisible(false);
        cardBtn.setManaged(false);

        // clicking "Back" resets the Pay/Cash?/Card? buttons and returns to mainScene without paying
        backBtn2.setOnAction(e -> {
            resetPayButtons();
            window.setScene(mainScene);
        });

        payBtn.setOnAction(e -> showPaymentChoices());
        cashBtn.setOnAction(e -> payByCash());
        cardBtn.setOnAction(e -> payByCard());

        // left half of payScene: stacks the "Bill" header, item ListView, and total Label vertically
        VBox leftPanel2 = new VBox(10, billLabel, orderedItems, totalLabel);
        leftPanel2.setAlignment(Pos.CENTER);
        leftPanel2.prefWidthProperty().bind(layout3.widthProperty().multiply(0.5));
        layout3.setLeft(leftPanel2);

        // right half of payScene: stacks the Pay / Cash? / Card? buttons vertically
        VBox rightPanel = new VBox(10, payBtn, cashBtn, cardBtn);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.prefWidthProperty().bind(layout3.widthProperty().multiply(0.5));
        layout3.setRight(rightPanel);

        // center the "Back" button along the bottom of layout3
        layout3.setBottom(backBtn2);
        BorderPane.setAlignment(backBtn2, Pos.CENTER);

        // create the payScene
        return new Scene(layout3, 500, 350);
    }

    // restore the payment buttons back to their default state (only "Pay" visible)
    private void resetPayButtons() {
        payBtn.setVisible(true);
        payBtn.setManaged(true);
        cashBtn.setVisible(false);
        cashBtn.setManaged(false);
        cardBtn.setVisible(false);
        cardBtn.setManaged(false);
    }

    // clicking "Pay" hides the Pay button and reveals the Cash? and Card? choices
    private void showPaymentChoices() {
        cashBtn.setVisible(true);
        cashBtn.setManaged(true);
        cardBtn.setVisible(true);
        cardBtn.setManaged(true);
        payBtn.setVisible(false);
        payBtn.setManaged(false);
    }

    // cleanup task run after a payment succeeds to free the table and return to mainScene
    private void makePay() {
        if (selectedTable != null) {
            activeTableQueue.remove(selectedTable); // remove table from active waiting queue
            tableOrders.remove(selectedTable);      // delete the table's stored order
            selectedTable = null;                   // clear active selection
        }

        // reset the bill display and refresh both TableViews so the table becomes available again
        orderedItems.getItems().clear();
        totalLabel.setText("Total: $0.00");
        resetPayButtons();
        refreshMainTableFromQueue();
        pickerTableList.refresh();
        window.setScene(mainScene);
    }

    // shared completion handler accepting any PaymentMethod (Cash or Card) and the total amount paid
    private void finishPayment(PaymentMethod method, BigDecimal amountPaid) {
        LinkedList<MenuItem> paidOrder = tableOrders.get(selectedTable);
        int itemCount = (paidOrder != null) ? paidOrder.size() : 0;

        // logs payment confirmation and toString() receipt to the console; establishes polymorphism
        System.out.println(selectedTable + " has paid for their order with their " + method.paymentMethod() + ".");
        System.out.println(method);

        restaurant.checkout(selectedTable, method);

        // show a popup receipt before makePay clears selectedTable
        Alert confirmAlert = new Alert(Alert.AlertType.INFORMATION);
        confirmAlert.setTitle("Thank You for Paying!");
        confirmAlert.setHeaderText(selectedTable + " has paid their bill with their " + method.paymentMethod() + "!");
        confirmAlert.setContentText("Items Paid For: " + itemCount + "\n" + method.toString());
        confirmAlert.showAndWait();

        makePay();
    }

    // handles cash payments by prompting for cash tendered and calculating change due
    private void payByCash() {
        LinkedList<MenuItem> order = tableOrders.get(selectedTable);
        BigDecimal total = (order != null) ? MenuUtils.calculateSubtotal(order) : BigDecimal.ZERO;

        // sets up dialog for popup window, pre-fill the dialog with the exact bill total for convenience
        TextInputDialog cashDialog = new TextInputDialog(total.toString());
        cashDialog.setTitle("Cash Payment");
        cashDialog.setHeaderText("Total Due: $" + total);
        cashDialog.setContentText("Enter cash tendered:");

        Optional<String> result = cashDialog.showAndWait();
        if (result.isPresent()) {
            try {
                BigDecimal tendered = new BigDecimal(result.get().trim());

                // prevent negative numbers from being entered
                if (tendered.compareTo(BigDecimal.ZERO) < 0) {
                    Alert negAlert = new Alert(Alert.AlertType.WARNING, "Cash tendered cannot be negative.");
                    negAlert.showAndWait();
                    return;
                }

                // attempt payment; pay() returns true only if tendered >= total
                Cash cashPayment = new Cash(total);
                if (cashPayment.pay(tendered)) {
                    finishPayment(cashPayment, tendered);
                } else {
                    Alert shortAlert = new Alert(Alert.AlertType.WARNING,
                        "Insufficient cash. Remaining balance: $" + cashPayment.remaining);
                    shortAlert.showAndWait();
                }
            } catch (NumberFormatException ex) { // catches non-numeric inputs
                Alert invalidAlert = new Alert(Alert.AlertType.ERROR, "Please enter a valid dollar amount.");
                invalidAlert.showAndWait();
            }
        }
    }

    // handles card payments by prompting for an optional tip before charging the card
    private void payByCard() {
        LinkedList<MenuItem> order = tableOrders.get(selectedTable);
        BigDecimal total = (order != null) ? MenuUtils.calculateSubtotal(order) : BigDecimal.ZERO;

        // sets up dialog for popup window
        TextInputDialog tipDialog = new TextInputDialog("0.00");
        tipDialog.setTitle("Card Payment");
        tipDialog.setHeaderText("Total Due: $" + total);
        tipDialog.setContentText("Enter tip amount (optional):");

        Optional<String> result = tipDialog.showAndWait();
        if (result.isPresent()) {
            try {
                BigDecimal tipAmount = new BigDecimal(result.get().trim());

                // prevent negative numbers from being entered
                if (tipAmount.compareTo(BigDecimal.ZERO) < 0) {
                    Alert negAlert = new Alert(Alert.AlertType.WARNING, "Tip cannot be negative.");
                    negAlert.showAndWait();
                    return;
                }

                // create 'Card' payment, record tip if > 0, and complete checkout
                Card cardPayment = new Card(total);
                cardPayment.addTip(tipAmount);

                if (cardPayment.pay(total)) {
                    finishPayment(cardPayment, total.add(cardPayment.tip));
                }
            } catch (NumberFormatException ex) { // catches non-numeric inputs
                Alert invalidAlert = new Alert(Alert.AlertType.ERROR, "Please enter a valid tip amount.");
                invalidAlert.showAndWait();
            }
        }
    }

    //------------- RESTAURANT MENU SCENE --------------\\
    private Scene buildMenuScene() {
        // load all menu items from menu.txt using the static file-parsing helper
        ArrayList<MenuItem> loadedMenu = new ArrayList<>(restaurant.menu.getList());

        // create bounded generic managers (T extends MenuItem) to separate Food and Drink items
        MenuCategoryManager<Food> foodManager = new MenuCategoryManager<>();
        MenuCategoryManager<Drink> drinkManager = new MenuCategoryManager<>();

        // sort each loaded MenuItem into its matching category manager using runtime type checks
        for (MenuItem item : loadedMenu) {
            if (item instanceof Food) {
                foodManager.addItem((Food) item);
            } else if (item instanceof Drink) {
                drinkManager.addItem((Drink) item);
            }
        }

        // bind each manager's ObservableList directly to a JavaFX ListView for automatic UI updates
        foodListView = new ListView<>(foodManager.getAllItems());
        drinkListView = new ListView<>(drinkManager.getAllItems());

        // Enforce single-item selection across both lists so "Add to Order" never has two active picks:
        // selecting a Food clears any Drink selection
        foodListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                drinkListView.getSelectionModel().clearSelection();
            }
        });

        // selecting a Drink clears any Food selection
        drinkListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                foodListView.getSelectionModel().clearSelection();
            }
        });

        // demonstrate the wildcard helper method (List<? extends MenuItem>) on two distinct list types
        BigDecimal foodTotal = MenuUtils.calculateSubtotal(foodManager.getAllItems());
        BigDecimal drinkTotal = MenuUtils.calculateSubtotal(drinkManager.getAllItems());
        System.out.println("Food Subtotal: $" + foodTotal);
        System.out.println("Drink Subtotal: $" + drinkTotal);

        // main horizontal container holding two independent BorderPanes side by side
        HBox restaurantMenuLayout = new HBox(20);
        restaurantMenuLayout.setPadding(new Insets(15));

        BorderPane menuSection = buildMenuSection();
        BorderPane orderSection = buildOrderSection();

        // allow both BorderPanes to expand equally across the full width of the HBox
        HBox.setHgrow(menuSection, Priority.ALWAYS);
        HBox.setHgrow(orderSection, Priority.ALWAYS);

        // assemble both halves into the root layout
        restaurantMenuLayout.getChildren().addAll(orderSection, menuSection);

        // create the restaurntMenuScene
        return new Scene(restaurantMenuLayout, 700, 500);
    }

    //~~~~~~~~~~~~~~~~~~~Right Side: Menu Section~~~~~~~~~~~~~~~~~\\
    private BorderPane buildMenuSection() {
        // set preferred dimensions for both menu ListViews
        foodListView.setPrefWidth(200);
        foodListView.setPrefHeight(250);
        drinkListView.setPrefWidth(200);
        drinkListView.setPrefHeight(250);

        // Place the Food and Drink ListViews side by side inside the center of menuSection
        BorderPane menuSection = new BorderPane();
        HBox foodDrinkMenu = new HBox(10);
        foodDrinkMenu.setAlignment(Pos.CENTER_RIGHT);
        foodDrinkMenu.setPadding(new Insets(10, 0, 10, 0));
        foodDrinkMenu.getChildren().addAll(foodListView, drinkListView);
        menuSection.setCenter(foodDrinkMenu);

        // create 'Add to Order' and 'Undo' buttons to the bottom right of menuSection
        HBox bottomRightButtons = new HBox(10);
        bottomRightButtons.setAlignment(Pos.BOTTOM_RIGHT);
        Button addToOrderButton = new Button("Add to Order");
        Button UndoButton = new Button("Undo");
        bottomRightButtons.getChildren().addAll(addToOrderButton, UndoButton);
        menuSection.setBottom(bottomRightButtons);

        addToOrderButton.setOnAction(e -> addToOrder());
        UndoButton.setOnAction(e -> undoLastItem());

        // Create 'Foods' and 'Drinks' column labels aligned above their respective ListViews
        HBox topRightLabels = new HBox(150);
        topRightLabels.setAlignment(Pos.TOP_RIGHT);
        topRightLabels.setPadding(new Insets(0, 70, 0, 0));
        Label foodsLabel = new Label("Foods");
        Label drinksLabel = new Label("Drinks");
        foodsLabel.setFont(new Font("Arial", 22));
        drinksLabel.setFont(new Font("Arial", 22));
        topRightLabels.getChildren().addAll(foodsLabel, drinksLabel);
        menuSection.setTop(topRightLabels);

        return menuSection;
    }

    //~~~~~~~~~~~~~~~~~~~Left Side: Current Order Section~~~~~~~~~~~~~~~~~\\
    private BorderPane buildOrderSection() {
        currentOrderListView = new ListView<>();
        currentOrderListView.setPrefWidth(200);
        currentOrderListView.setPrefHeight(250);

        // place the active order ListView in the center of orderSection
        BorderPane orderSection = new BorderPane();
        HBox currentOrder = new HBox(10);
        currentOrder.setAlignment(Pos.CENTER_LEFT);
        currentOrder.setPadding(new Insets(10, 0, 10, 0));
        currentOrder.getChildren().addAll(currentOrderListView);
        orderSection.setCenter(currentOrder);

        // create 'Cancel' and 'Confirm Order' buttons aligned to the bottom left of orderSection
        HBox bottomLeftButtons = new HBox(10);
        bottomLeftButtons.setAlignment(Pos.BOTTOM_LEFT);
        Button cancelButton = new Button("Cancel");
        Button confirmOrderButton = new Button("Confirm Order");
        bottomLeftButtons.getChildren().addAll(cancelButton, confirmOrderButton);
        orderSection.setBottom(bottomLeftButtons);

        cancelButton.setOnAction(e -> cancelOrder());
        confirmOrderButton.setOnAction(e -> confirmOrder());

        // create 'Current Order' label at the top left of orderSection
        HBox topLeftLabels = new HBox(10);
        topLeftLabels.setAlignment(Pos.TOP_LEFT);
        topLeftLabels.setPadding(new Insets(0, 0, 0, 30));
        Label currentOrderLabel = new Label("Current Order");
        currentOrderLabel.setFont(new Font("Arial", 22));
        topLeftLabels.getChildren().addAll(currentOrderLabel);
        orderSection.setTop(topLeftLabels);

        return orderSection;
    }

    // adds whichever Food or Drink is currently highlighted to both the backend LinkedList and visual ListView
    private void addToOrder() {
        Food selectedFood = foodListView.getSelectionModel().getSelectedItem();
        Drink selectedDrink = drinkListView.getSelectionModel().getSelectedItem();

        // null checks prevent NullPointerException if "Add to Order" is clicked with nothing selected
        if (selectedFood != null) {
            currentOrderList.add(selectedFood);
            currentOrderListView.getItems().add(selectedFood);
            foodListView.getSelectionModel().clearSelection(); // reset highlight after adding
        } else if (selectedDrink != null) {
            currentOrderList.add(selectedDrink);
            currentOrderListView.getItems().add(selectedDrink);
            drinkListView.getSelectionModel().clearSelection(); // reset highlight after adding
        }
    }

    // removes the most recently added item (LIFO) from both the LinkedList and the visual ListView
    private void undoLastItem() {
        // guard against empty lists so clicking Undo on an empty order does not throw NoSuchElementException
        if (!currentOrderList.isEmpty()) {
            // remove the tail element from the LinkedList
            currentOrderList.removeLast();

            // remove the matching bottom row from the visual ListView by index
            int lastIndex = currentOrderListView.getItems().size() - 1;
            currentOrderListView.getItems().remove(lastIndex);
        }
    }

    // discards the in-progress order, clears selections, releases the table, and returns to pickerScene
    private void cancelOrder() {
        currentOrderList.clear();
        currentOrderListView.getItems().clear();
        foodListView.getSelectionModel().clearSelection();
        drinkListView.getSelectionModel().clearSelection();

        // clear selectedTable since this order was canceled before being confirmed
        selectedTable = null;

        // return to pickerScene
        window.setScene(pickerScene);
    }

    // validates the order, binds it to selectedTable, updates mainScene, and resets the menu screen
    private void confirmOrder() {
        // block empty orders from being submitted
        if (currentOrderList.isEmpty()) {
            Alert emptyAlert = new Alert(Alert.AlertType.WARNING, "Your order is empty.");
            emptyAlert.showAndWait();
            return;
        }

        // create a defensive copy of currentOrderList so clearing currentOrderList later won't erase saved items
        LinkedList<MenuItem> savedOrder = new LinkedList<>(currentOrderList);
        // bind this order to the chosen table name in the map and log it in completedOrders
        tableOrders.put(selectedTable, savedOrder);
        completedOrders.add(savedOrder);

        restaurant.placeOrder(selectedTable, savedOrder);

        // add the table to the active queue so it appears on the right side of mainScene
        if (!activeTableQueue.contains(selectedTable)) {
            activeTableQueue.offer(selectedTable);
        }

        // calculate the order subtotal using the wildcard helper method
        BigDecimal orderTotal = MenuUtils.calculateSubtotal(savedOrder);

        // display a confirmation dialog summarizing the table, item count, and subtotal
        Alert confirmAlert = new Alert(Alert.AlertType.INFORMATION);
        confirmAlert.setTitle("Thank You for Ordering!");
        confirmAlert.setHeaderText("Order confirmed for " + selectedTable + "!");
        confirmAlert.setContentText("Items ordered: " + savedOrder.size() + "\nTotal: $" + orderTotal);
        confirmAlert.showAndWait();

        // reset the menu UI and clear selectedTable so the next customer starts with a clean slate
        currentOrderList.clear();
        currentOrderListView.getItems().clear();
        foodListView.getSelectionModel().clearSelection();
        drinkListView.getSelectionModel().clearSelection();
        selectedTable = null;

        // rebuild the active-tables TableView on mainScene and switch back to the main screen
        refreshMainTableFromQueue();
        window.setScene(mainScene);
    }

    //~~~~~~~~~~~~~~~~~~~TableView Helper Methods~~~~~~~~~~~~~~~~~\\
    // builds a reusable two-column TableView configured either for table selection (true) or active-order payment (false)
    private TableView<String[]> createTwoColumnTable(boolean isPickerScene) {
        TableView<String[]> tableView = new TableView<>();

        // top-level grouped header spanning across both columns, determined by isPickerScene value
        TableColumn<String[], String> table = new TableColumn<>(
            isPickerScene ? "Select a Table:" : "Tables with Orders:"
        );

        // left column: pulls index [0] from each String[] row, determined by isPickerScene value
        TableColumn<String[], String> col1 = new TableColumn<>(
            isPickerScene ? "Odd Number Tables" : "Click a Table to..."
        );
        col1.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));

        // right column: pulls index [1] from each String[] row, determined by isPickerScene value
        TableColumn<String[], String> col2 = new TableColumn<>(
            isPickerScene ? "Even Number Tables" : "Pay for Their Order!"
        );
        col2.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));

        // turn every non-empty cell in both columns into a clickable Button
        makeButtonColumn(col1, isPickerScene);
        makeButtonColumn(col2, isPickerScene);

        // stretch both columns evenly so they fill the entire width of the TableView
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // add columns to 'table', then add 'table' to 'tableView'
        table.getColumns().addAll(col1, col2);
        tableView.getColumns().add(table);

        return tableView;
    }

    // customizes a 'TableColumn' so each cell renders a full-width button instead of plain text
    private void makeButtonColumn(TableColumn<String[], String> column, boolean isPickerScene) {
        column.setCellFactory(col -> new TableCell<String[], String>() {
            private final Button btn = new Button();

            {
                // make the button fill the cell width and bind its label directly to the cell's String value
                btn.setMaxWidth(Double.MAX_VALUE);
                btn.textProperty().bind(itemProperty());

                // hide the button whenever a cell is empty or contains an empty string (e.g., odd number of active tables)
                btn.visibleProperty().bind(
                    emptyProperty().not()
                        .and(itemProperty().isNotNull())
                        .and(itemProperty().isNotEqualTo(""))
                );

                // set button functions differently depending on whether this table is on pickerScene or mainScene
                btn.setOnAction(event -> {
                    if (isPickerScene) {
                        pickTable(getItem());
                    } else {
                        openBill(getItem());
                    }
                });
            }

            // called by JavaFX whenever a cell's data changes or refreshes
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null); // clear default text so only the button graphic is shown

                if (empty || item == null || item.isEmpty()) {
                    setGraphic(null);
                } else {
                    // gray out occupied tables on pickerScene so users see they are unavailable
                    btn.setDisable(isPickerScene && activeTableQueue.contains(item));
                    setGraphic(btn);
                }
            }
        });
    }

    // pickerScene: allow ordering only if the table does not already have an active order
    private void pickTable(String tableName) {
        if (!activeTableQueue.contains(tableName)) {
            selectedTable = tableName;
            window.setScene(restaurantMenuScene);
        } else {
            Alert occupiedAlert = new Alert(Alert.AlertType.WARNING,
                tableName + " already has an active order!");
            occupiedAlert.showAndWait();
        }
    }

    // mainScene: load the clicked table's saved order and subtotal into payScene
    private void openBill(String tableName) {
        selectedTable = tableName;
        LinkedList<MenuItem> orderForTable = tableOrders.get(selectedTable);

        orderedItems.getItems().clear();
        if (orderForTable != null) {
            orderedItems.getItems().addAll(orderForTable);
            BigDecimal total = MenuUtils.calculateSubtotal(orderForTable);
            totalLabel.setText(String.format("Total: $%.2f", total));
        } else {
            totalLabel.setText("Total: $0.00");
        }

        window.setScene(payScene);
    }

    // rebuilds the two-column active-tables grid on mainScene from activeTableQueue
    private void refreshMainTableFromQueue() {
        ObservableList<String[]> rows = FXCollections.observableArrayList();
        List<String> list = new ArrayList<>(activeTableQueue);

        // step through the queue two tables at a time to form [leftColumn, rightColumn] pairs
        for (int i = 0; i < list.size(); i += 2) {
            String first = list.get(i);
            // if an odd number of tables are active, leave the second slot blank ("")
            String second = (i + 1 < list.size()) ? list.get(i + 1) : "";
            rows.add(new String[]{first, second});
        }

        // push the updated rows into mainTableList and force a visual refresh
        mainTableList.setItems(rows);
        mainTableList.refresh();
    }

    // lauch the JavaFX application
    public static void main(String[] args) {
        launch(args);
    }
}
