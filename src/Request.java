import java.util.UUID;
public class Request {
    String requestId;
    String clientId;
    String payload;
    long submittedAtMillis;
    public Request(String clientId, String payload) {
        this.requestId = UUID.randomUUID().toString();
        this.clientId = clientId;
        this.payload = payload;
        this.submittedAtMillis = System.currentTimeMillis();
    }
    @Override
    public String toString() {
        return "Request{id='" + requestId + "', client='" + clientId + "', payload='" + payload + "', at=" + submittedAtMillis + '}';
    }
}
