import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
public class QueueManager {
    static class RequestWrapper {
        Request request;
        int clientPriority;
        long seq;

        RequestWrapper(Request request, int clientPriority, long seq) {
            this.request = request;
            this.clientPriority = clientPriority;
            this.seq = seq;
        }
    }
    private final PriorityQueue<RequestWrapper> queue;
    private final Map<String, Client> clients = new HashMap<>();
    private final Map<String, RequestStats> statsByClient = new HashMap<>();
    private final AtomicLong seq = new AtomicLong(0);
    public QueueManager() {
        Comparator<RequestWrapper> cmp = (a, b) -> {
            int p = Integer.compare(b.clientPriority, a.clientPriority);
            if (p != 0) return p;
            return Long.compare(a.seq, b.seq);
        };
        queue = new PriorityQueue<>(cmp);
    }
    public void registerClient(String id, String name, int priority) {
        clients.put(id, new Client(id, name, priority));
        statsByClient.putIfAbsent(id, new RequestStats());
        System.out.println("Registered client: " + id + " (" + name + ") with priority " + priority);
    }
    public void setPriority(String clientId, int newPriority) {
        Client c = clients.get(clientId);
        if (c == null) {
            System.out.println("Client not found: " + clientId);
            return;
        }
        c.priority = newPriority;
        System.out.println("Updated priority for " + clientId + " => " + newPriority);
    }
    public void enqueue(Request r) {
        Client c = clients.get(r.clientId);
        if (c == null) {
            registerClient(r.clientId, r.clientId, 1);
            c = clients.get(r.clientId);
            System.out.println("Auto-registered client with default priority=1: " + r.clientId);
        }
        long s = seq.getAndIncrement();
        queue.add(new RequestWrapper(r, c.priority, s));
        System.out.println("Enqueued: " + r.requestId + " from client " + r.clientId + " (priority=" + c.priority + ")");
    }
    public Request peek() {
        RequestWrapper w = queue.peek();
        return w == null ? null : w.request;
    }
    public Request processNext() {
        RequestWrapper w = queue.poll();
        if (w == null) return null;
        long processing = 50 + (long) (Math.random() * 250);
        statsByClient.putIfAbsent(w.request.clientId, new RequestStats());
        statsByClient.get(w.request.clientId).record(processing);
        System.out.println("Processed request " + w.request.requestId + " from " + w.request.clientId + " (processing=" + processing + " ms)");
        return w.request;
    }
    public List<Request> listQueueSnapshot() {
        List<RequestWrapper> copy = new ArrayList<>(queue);
        copy.sort(queue.comparator());
        List<Request> res = new ArrayList<>();
        for (RequestWrapper w : copy) res.add(w.request);
        return res;
    }
    public RequestStats getStats(String clientId) {
        return statsByClient.get(clientId);
    }
    public void printStatsAll() {
        System.out.println("-- Queue statistics --");
        for (Map.Entry<String, RequestStats> e : statsByClient.entrySet()) {
            Client c = clients.get(e.getKey());
            System.out.println((c == null ? e.getKey() : c.name + "(" + c.id + ")") + " -> " + e.getValue());
        }
    }
}
