import java.util.LinkedList;
import java.util.Queue;

class QueueOfOrder implements AutoSave{
    Queue<Order> orderQueue;
    String memory_path;
    public QueueOfOrder() {
        orderQueue = new LinkedList<>();
    }

    public void setMemory_path(String path) {
        memory_path = path;
    }

    public void addOrder(Order ord) {
        orderQueue.add(ord);
    }
}