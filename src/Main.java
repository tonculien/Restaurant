import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // --- Scene 1 ---
        Button toSettings = new Button("Go to Settings");
        VBox menuRoot = new VBox(10, new Label("Main Menu"), toSettings);
        Scene menuScene = new Scene(menuRoot, 800, 600);

        // --- Scene 2 ---
        Button back = new Button("Back");
        VBox settingsRoot = new VBox(10, new Label("Settings"), back);
        Scene settingsScene = new Scene(settingsRoot, 800, 600);

        // --- Chuyển scene khi bấm nút (event handler) ---
        toSettings.setOnAction(e -> stage.setScene(settingsScene));
        back.setOnAction(e -> stage.setScene(menuScene));

        stage.setScene(menuScene);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}