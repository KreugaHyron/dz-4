public class Client {
    String id;
    String name;
    int priority;
    public Client(String id, String name, int priority) {
        this.id = id;
        this.name = name;
        this.priority = priority;
    }
    @Override
    public String toString() {
        return "Client{id='" + id + "', name='" + name + "', priority=" + priority + '}';
    }
}
