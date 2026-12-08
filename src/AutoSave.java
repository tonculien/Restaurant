import java.io.FileWriter;
import java.io.IOException;

interface AutoSave {
    String getPath();
    String dataToSave();
    void saved(boolean b);
    default void save() {
        try (FileWriter writer = new FileWriter(getPath())) {
            writer.write(dataToSave());
            saved(true);
        } catch (IOException e) {
            saved(false);
            System.err.println("Failed to save.");
        }

    }
}
interface Savable {
    String getComponent();
}
