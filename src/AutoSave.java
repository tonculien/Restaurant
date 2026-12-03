import java.io.FileWriter;
import java.io.IOException;

interface AutoSave {
    String file_path = "";
    String dataToSave();
    default void save() {
        try (FileWriter writer = new FileWriter("src/data/history-payment.txt")) {
            writer.write(dataToSave());
        } catch (IOException e) {
            System.err.println("Failed to save.");
        }
    }
}
interface Savable {
    String getComponent();
}
