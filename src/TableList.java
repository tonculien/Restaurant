import java.util.LinkedList;
import java.util.List;

class TableList implements AutoSave {
    List<Table> tables;
    String path;
    public TableList() {
        tables = new LinkedList<>();
    }
    public boolean addTable(Table table) {
        for (Table value : tables) {
            if (value.equals(table)) return false;
        }
        tables.add(table);
        return true;
    }

    public String dataToSave() {
        String str = "";
    }
}
