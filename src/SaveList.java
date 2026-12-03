import java.util.LinkedList;
import java.util.List;

class SaveList<T> implements AutoSave {
    List<T> list;
    public SaveList () {
        list = new LinkedList<>();
    }

    public boolean put(T t) {
        for (T item: list) {
            if (t.equals(item)) return false;
        }
        list.add(t);
        return true;
    }

    public

}
