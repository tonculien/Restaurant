
package lab6javafxevanavery;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class TableSelectionExample extends Application {

    public static class RestaurantTable {
        private int tableNumber;
        private int seats;
        private boolean isOccupied;

        public RestaurantTable(int tableNumber, int seats, boolean isOccupied) {
            this.tableNumber = tableNumber;
            this.seats = seats;
            this.isOccupied = isOccupied;
        }

        public int getTableNumber() { return tableNumber; }
        public int getSeats() { return seats; }
        public boolean isOccupied() { return isOccupied; }
        public void setOccupied(boolean occupied) { isOccupied = occupied; }
    }

    @Override
    public void start(Stage primaryStage) {
        // 1. Sample table data (enough items to test the scroll bar)
        ObservableList<RestaurantTable> tables = FXCollections.observableArrayList(
            new RestaurantTable(1, 2, false),
            new RestaurantTable(2, 4, true),
            new RestaurantTable(3, 6, false),
            new RestaurantTable(4, 2, false),
            new RestaurantTable(5, 8, false),
            new RestaurantTable(6, 4, true),
            new RestaurantTable(7, 2, false),
            new RestaurantTable(8, 4, false)
        );

        // 2. Create the ListView and custom CellFactory
        ListView<RestaurantTable> tableListView = new ListView<>(tables);
        tableListView.setPrefHeight(180); // Small height forces the scroll bar to appear

        tableListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(RestaurantTable table, boolean empty) {
                super.updateItem(table, empty);

                if (empty || table == null) {
                    setText(null);
                    setDisable(false);
                } else {
                    String status = table.isOccupied() ? "Occupied" : "Available";
                    setText("Table " + table.getTableNumber() + " (" + table.getSeats() + " seats) - " + status);

                    if (table.isOccupied()) {
                        setTextFill(Color.GRAY);
                        setDisable(true);
                    } else {
                        setTextFill(Color.GREEN);
                        setDisable(false);
                    }
                }
            }
        });

        // 3. Add a button and status label to test selecting and updating a table
        Label statusLabel = new Label("Select an available table below:");
        Button seatButton = new Button("Seat Guests at Selected Table");

        seatButton.setOnAction(e -> {
            RestaurantTable selected = tableListView.getSelectionModel().getSelectedItem();
            if (selected != null && !selected.isOccupied()) {
                selected.setOccupied(true);
                tableListView.getSelectionModel().clearSelection();
                tableListView.refresh(); // Updates the cell text and color immediately
                statusLabel.setText("Guests seated at Table " + selected.getTableNumber() + "!");
            } else {
                statusLabel.setText("Please select an available table first.");
            }
        });

        // 4. Arrange everything in a VBox and display the Stage
        VBox root = new VBox(10, statusLabel, tableListView, seatButton);
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 320, 280);
        primaryStage.setTitle("Restaurant Table Selector");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Standard main method required to launch a JavaFX application
    public static void main(String[] args) {
        launch(args);
    }
}
