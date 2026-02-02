import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
public class Main {
    public static void main(String[] args) {
        QueueManager qm = new QueueManager();
        TaxDatabase tax = new TaxDatabase();
        qm.registerClient("c1", "Client One", 2);
        qm.registerClient("c2", "Client Two", 10);
        tax.addPerson("111", "Ivan Tarkov", "Kyiv");
        tax.addPerson("222", "Maria Antonescu", "Bucharest");
        Scanner sc = new Scanner(System.in);
        printHelp();
        while (true) {
            System.out.print("\n> ");
            if (!sc.hasNextLine()) break;
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) {
                System.out.println("Exiting...\nFinal statistics:");
                qm.printStatsAll();
                System.out.println("-- Tax DB snapshot --");
                tax.printAll();
                break;
            }
            try {
                handleCommand(line, qm, tax, sc);
            } catch (Exception ex) {
                System.err.println("Error handling command: " + ex.getMessage());
                ex.printStackTrace(System.err);
            }
        }
        sc.close();
    }
    private static void handleCommand(String line, QueueManager qm, TaxDatabase tax, Scanner sc) {
        List<String> parts = splitArgs(line);
        if (parts.isEmpty()) return;
        String cmd = parts.get(0);
        switch (cmd.toLowerCase()) {
            case "help":
                printHelp();
                break;
            case "queue":
                handleQueueCommand(parts.subList(1, parts.size()), qm);
                break;
            case "tax":
                handleTaxCommand(parts.subList(1, parts.size()), tax);
                break;
            default:
                System.out.println("Unknown top-level command. Type 'help' for usage.");
        }
    }
    private static void handleQueueCommand(List<String> args, QueueManager qm) {
        if (args.isEmpty()) {
            System.out.println("queue subcommands: register, set-priority, enqueue, list, peek, process, stats");
            return;
        }
        String sub = args.get(0).toLowerCase();
        try {
            switch (sub) {
                case "register": {
                    if (args.size() < 4) { System.out.println("Usage: queue register <clientId> <name> <priority>"); break; }
                    String id = args.get(1);
                    String name = args.get(2);
                    int p = Integer.parseInt(args.get(3));
                    qm.registerClient(id, name, p);
                    break;
                }
                case "set-priority": {
                    if (args.size() < 3) { System.out.println("Usage: queue set-priority <clientId> <priority>"); break; }
                    String id = args.get(1);
                    int p = Integer.parseInt(args.get(2));
                    qm.setPriority(id, p);
                    break;
                }
                case "enqueue": {
                    if (args.size() < 3) { System.out.println("Usage: queue enqueue <clientId> <payload>"); break; }
                    String id = args.get(1);
                    String payload = args.get(2);
                    qm.enqueue(new Request(id, payload));
                    break;
                }
                case "list": {
                    List<Request> q = qm.listQueueSnapshot();
                    if (q.isEmpty()) System.out.println("Queue is empty.");
                    for (Request r : q) System.out.println(r);
                    break;
                }
                case "peek": {
                    Request r = qm.peek();
                    System.out.println(r == null ? "Queue empty" : r);
                    break;
                }
                case "process": {
                    Request r = qm.processNext();
                    if (r == null) System.out.println("Queue empty");
                    break;
                }
                case "stats": {
                    if (args.size() < 2) { System.out.println("Usage: queue stats <clientId>"); break; }
                    String id = args.get(1);
                    RequestStats st = qm.getStats(id);
                    if (st == null) System.out.println("No stats for client: " + id);
                    else System.out.println(st);
                    break;
                }
                default:
                    System.out.println("Unknown queue command: " + sub);
            }
        } catch (NumberFormatException nfe) {
            System.out.println("Number format error: " + nfe.getMessage());
        }
    }
    private static void handleTaxCommand(List<String> args, TaxDatabase tax) {
        if (args.isEmpty()) {
            System.out.println("tax subcommands: add-person, add-fine, print-all, print-person, print-type, print-city, delete-fine, replace-person, replace-fines");
            return;
        }
        String sub = args.get(0).toLowerCase();
        try {
            switch (sub) {
                case "add-person": {
                    if (args.size() < 4) { System.out.println("Usage: tax add-person <personId> <name> <city>"); break; }
                    String id = args.get(1);
                    String name = args.get(2);
                    String city = args.get(3);
                    tax.addPerson(id, name, city);
                    break;
                }
                case "add-fine": {
                    if (args.size() < 6) { System.out.println("Usage: tax add-fine <personId> <type> <amount> <yyyy-MM-dd> <reason>"); break; }
                    String pid = args.get(1);
                    String type = args.get(2);
                    double amt = Double.parseDouble(args.get(3));
                    LocalDate d = LocalDate.parse(args.get(4));
                    String reason = args.get(5);
                    tax.addFine(pid, new Fine(type, amt, d, reason));
                    break;
                }
                case "print-all": {
                    tax.printAll();
                    break;
                }
                case "print-person": {
                    if (args.size() < 2) { System.out.println("Usage: tax print-person <personId>"); break; }
                    tax.printPerson(args.get(1));
                    break;
                }
                case "print-type": {
                    if (args.size() < 2) { System.out.println("Usage: tax print-type <type>"); break; }
                    tax.printByType(args.get(1));
                    break;
                }
                case "print-city": {
                    if (args.size() < 2) { System.out.println("Usage: tax print-city <city>"); break; }
                    tax.printByCity(args.get(1));
                    break;
                }
                case "delete-fine": {
                    if (args.size() < 3) { System.out.println("Usage: tax delete-fine <personId> <fineId>"); break; }
                    boolean ok = tax.deleteFine(args.get(1), args.get(2));
                    System.out.println(ok ? "Deleted fine" : "Fine not found");
                    break;
                }
                case "replace-person": {
                    if (args.size() < 4) { System.out.println("Usage: tax replace-person <personId> <newName> <newCity>"); break; }
                    tax.replacePerson(args.get(1), args.get(2), args.get(3));
                    break;
                }
                case "replace-fines": {
                    if (args.size() < 2) { System.out.println("Usage: tax replace-fines <personId>"); break; }
                    String id = args.get(1);
                    tax.replaceFines(id, Collections.emptyList());
                    System.out.println("Fines cleared for " + id + ". Add new fines with 'tax add-fine'.");
                    break;
                }
                default:
                    System.out.println("Unknown tax command: " + sub);
            }
        } catch (NumberFormatException nfe) {
            System.out.println("Number format error: " + nfe.getMessage());
        } catch (DateTimeParseException dte) {
            System.out.println("Date parse error: expected yyyy-MM-dd: " + dte.getMessage());
        }
    }
    private static List<String> splitArgs(String line) {
        List<String> parts = new ArrayList<>();
        boolean inQuote = false;
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
                continue;
            }
            if (Character.isWhitespace(c) && !inQuote) {
                if (cur.length() > 0) {
                    parts.add(cur.toString());
                    cur.setLength(0);
                }
            } else {
                cur.append(c);
            }
        }
        if (cur.length() > 0) parts.add(cur.toString());
        return parts;
    }
    private static void printHelp() {
        System.out.println("Simple CLI for: (1) priority request queue with stats, (2) tax fines DB\n");
        System.out.println("Top-level commands: help, exit, queue <...>, tax <...>");
        System.out.println("Queue commands:");
        System.out.println("  queue register <clientId> <name> <priority>");
        System.out.println("  queue set-priority <clientId> <priority>");
        System.out.println("  queue enqueue <clientId> <payload>");
        System.out.println("  queue list");
        System.out.println("  queue peek");
        System.out.println("  queue process");
        System.out.println("  queue stats <clientId>");
        System.out.println("Tax commands:");
        System.out.println("  tax add-person <personId> <name> <city>");
        System.out.println("  tax add-fine <personId> <type> <amount> <yyyy-MM-dd> <reason>");
        System.out.println("  tax print-all");
        System.out.println("  tax print-person <personId>");
        System.out.println("  tax print-type <type>");
        System.out.println("  tax print-city <city>");
        System.out.println("  tax delete-fine <personId> <fineId>");
        System.out.println("  tax replace-person <personId> <newName> <newCity>");
        System.out.println("  tax replace-fines <personId>   (clears all fines for that person)");
    }
}
