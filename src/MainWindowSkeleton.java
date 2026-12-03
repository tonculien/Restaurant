package mainwindowskeleton;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainWindowSkeleton extends Application {

    private Stage window;
    private Scene scene1;
    
    @Override
    public void start(Stage primaryStage) {
        
        TableView<String[]> tableList = new TableView<>();
        
        window = primaryStage;
        window.setTitle("Restaurant");
        
        TableColumn<String[], String> tables = new TableColumn<>("List of Tables");
        
        TableColumn<String[], String> tableOddCol = new TableColumn<>("Odd Number Tables");
        tableOddCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));

        TableColumn<String[], String> tableEvenCol = new TableColumn<>("Even Number Tables");
        tableEvenCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));
        
        makeButtonColumn(tableOddCol);
        makeButtonColumn(tableEvenCol);
        
        tableOddCol.prefWidthProperty().bind(tableList.widthProperty().multiply(0.48));
        tableEvenCol.prefWidthProperty().bind(tableList.widthProperty().multiply(0.48));
        
        tables.getColumns().addAll(tableOddCol, tableEvenCol);
        tableList.getColumns().add(tables);

        tableList.getItems().addAll(
            new String[]{"Table #1", "Table #2"},
            new String[]{"Table #3", "Table #4"},
            new String[]{"Table #5", "Table #6"},
            new String[]{"Table #7", "Table #8"},
            new String[]{"Table #9", "Table #10"},
            new String[]{"Table #11", "Table #12"},
            new String[]{"Table #13", "Table #14"},
            new String[]{"Table #15", "Table #16"},
            new String[]{"Table #17", "Table #18"},
            new String[]{"Table #19", "Table #20"}
        );
        
        BorderPane layout1 = new BorderPane();
        tableList.prefWidthProperty().bind(layout1.widthProperty().multiply(0.5));
        layout1.setRight(tableList);
        scene1 = new Scene(layout1, 350, 200);

        window.setScene(scene1);
        window.show();
    }
    
    private void makeButtonColumn(TableColumn<String[], String> column) {
        column.setCellFactory(col -> new TableCell<String[], String>() {
            private final Button btn = new Button();

            {
                btn.setMaxWidth(Double.MAX_VALUE);
                
                btn.setOnAction(event -> {
                    String tableName = getItem();
                    System.out.println("Clicked: " + tableName);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    btn.setText(item);
                    setGraphic(btn);
                }
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
