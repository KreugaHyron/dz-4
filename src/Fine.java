import java.time.LocalDate;
import java.util.UUID;
public class Fine {
    String fineId;
    String type;
    double amount;
    LocalDate date;
    String reason;
    public Fine(String type, double amount, LocalDate date, String reason) {
        this.fineId = UUID.randomUUID().toString();
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.reason = reason;
    }
    @Override
    public String toString() {
        return "Fine{id='" + fineId + "', type='" + type + "', amount=" + amount + ", date=" + date + ", reason='" + reason + "'}";
    }
}
