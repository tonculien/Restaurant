import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

class SaveList<T> implements AutoSave {
    private LinkedList<T> list;
    private String file_path;
    public boolean isSaved;

    public SaveList() {
        list = new LinkedList<>();

    }

    public String getPath() {
        return file_path;
    }

    public void setPath(String path) {
        file_path = path;
    }

    public boolean add(T t) {
        return list.add(t);
    }

    public void addAll(List<? extends T> tList) {
        for (T t: tList) {
            this.add(t);
        }
    }

    public boolean put(T t) {
        for (T item: list) {
            if (t.equals(item)) return false;
        }
        list.add(t);
        saved(false);
        return true;
    }

    public void putAll(List<? extends T> tList) {
        for (T t: tList) {
            this.put(t);
        }
    }

    public boolean remove(T t) {
        saved(false);
        return list.remove(t);
    }

    public List<T> getList() {
        return list;
    }

    public String dataToSave() {
        StringBuilder body = new StringBuilder();
        for (T item : list) {
            String part;
            if (item instanceof Savable s)
                part = s.getComponent();
            else if (item instanceof SaveList<?> sub)
                part = "[\n" + sub.dataToSave().indent(1) + "]";
            else continue;

            if (!body.isEmpty()) body.append(",\n");
            body.append(part);
        }
        return body.toString();
    }

    public void saved(boolean b) {
        isSaved = b;
    }

    @Override
    public void save() {
        AutoSave.super.save();
    }
}

class SaveQueue<T> implements AutoSave {
    private Queue<T> queue;
    String filePath;

    public boolean isSaved;

    public SaveQueue() {
        queue = new LinkedList<>();
    }

    public boolean add(T t) {
        for (T item: queue) {
            if (t.equals(item)) return false;
        }
        queue.add(t);
        saved(false);
        return true;
    }

    public String getPath() {
        return filePath;
    }

    public void setPath(String path) {
        filePath = path;
    }

    public void addAll(List<T> tList) {
        for (T t: tList) {
            this.add(t);
        }
    }

    public boolean remove(T t) {
        saved(false);
        return queue.remove(t);
    }

    public Queue<T> getQueue() {
        return queue;
    }

    public String dataToSave() {
        StringBuilder body = new StringBuilder();
        for (T item : queue) {
            String part;
            if (item instanceof Savable s)
                part = s.getComponent();
            else if (item instanceof SaveList<?> sub)
                part = "[\n" + sub.dataToSave().indent(1) + "]";
            else continue;

            if (!body.isEmpty()) body.append(",\n");
            body.append(part);
        }
        return body.toString();
    }

    public void saved(boolean b) {
        isSaved = b;
    }

    @Override
    public void save() {
        AutoSave.super.save();
    }
}

class SaveStack<T> implements AutoSave {
    private Stack<T> stack;
    private String file_path;
    public boolean isSaved;

    public SaveStack() {
        stack = new Stack<>();

    }

    public String getPath() {
        return file_path;
    }

    public void setPath(String path) {
        file_path = path;
    }

    public boolean add(T t) {
        return stack.add(t);
    }

    public void addAll(List<? extends T> tList) {
        for (T t: tList) {
            this.add(t);
        }
    }

    public boolean put(T t) {
        for (T item: stack) {
            if (t.equals(item)) return false;
        }
        stack.add(t);
        saved(false);
        return true;
    }

    public void putAll(List<? extends T> tList) {
        for (T t: tList) {
            this.put(t);
        }
    }

    public boolean remove(T t) {
        saved(false);
        return stack.remove(t);
    }

    public List<T> getStack() {
        return stack;
    }

    public String dataToSave() {
        StringBuilder body = new StringBuilder();
        for (T item : stack) {
            String part;
            if (item instanceof Savable s)
                part = s.getComponent();
            else if (item instanceof SaveList<?> sub)
                part = "[\n" + sub.dataToSave().indent(1) + "]";
            else continue;

            if (!body.isEmpty()) body.append(",\n");
            body.append(part);
        }
        return body.toString();
    }

    public void saved(boolean b) {
        isSaved = b;
    }

    @Override
    public void save() {
        AutoSave.super.save();
    }
}
