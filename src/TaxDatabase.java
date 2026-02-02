import java.util.*;
public class TaxDatabase {
    private final Map<String, Person> persons = new HashMap<>();
    private final Map<String, List<Fine>> finesByPerson = new HashMap<>();
    public void addPerson(String id, String name, String city) {
        persons.put(id, new Person(id, name, city));
        finesByPerson.putIfAbsent(id, new ArrayList<>());
        System.out.println("Added/Updated person: " + id);
    }
    public void addFine(String personId, Fine fine) {
        if (!persons.containsKey(personId)) {
            System.out.println("Person not found: " + personId + "; create person first using 'tax add-person'");
            return;
        }
        finesByPerson.putIfAbsent(personId, new ArrayList<>());
        finesByPerson.get(personId).add(fine);
        System.out.println("Added fine " + fine.fineId + " to person " + personId);
    }
    public void printAll() {
        System.out.println("-- Full Tax DB --");
        for (String pid : persons.keySet()) {
            printPerson(pid);
        }
    }
    public void printPerson(String personId) {
        Person p = persons.get(personId);
        if (p == null) {
            System.out.println("Person not found: " + personId);
            return;
        }
        System.out.println(p);
        List<Fine> fines = finesByPerson.getOrDefault(personId, Collections.emptyList());
        if (fines.isEmpty()) {
            System.out.println("  No fines.");
        } else {
            for (Fine f : fines) System.out.println("  " + f);
        }
    }
    public void printByType(String type) {
        System.out.println("-- Fines by type='" + type + "' --");
        for (Map.Entry<String, List<Fine>> e : finesByPerson.entrySet()) {
            for (Fine f : e.getValue()) {
                if (f.type.equalsIgnoreCase(type)) {
                    Person p = persons.get(e.getKey());
                    System.out.println((p == null ? e.getKey() : p.name + "(" + p.id + ")") + " -> " + f);
                }
            }
        }
    }
    public void printByCity(String city) {
        System.out.println("-- Fines by city='" + city + "' --");
        for (Map.Entry<String, Person> e : persons.entrySet()) {
            if (e.getValue().city.equalsIgnoreCase(city)) {
                String pid = e.getKey();
                List<Fine> fines = finesByPerson.getOrDefault(pid, Collections.emptyList());
                System.out.println(e.getValue());
                for (Fine f : fines) System.out.println("  " + f);
            }
        }
    }
    public boolean deleteFine(String personId, String fineId) {
        List<Fine> fines = finesByPerson.get(personId);
        if (fines == null) return false;
        Iterator<Fine> it = fines.iterator();
        while (it.hasNext()) {
            Fine f = it.next();
            if (f.fineId.equals(fineId)) {
                it.remove();
                return true;
            }
        }
        return false;
    }
    public void replacePerson(String id, String newName, String newCity) {
        Person p = persons.get(id);
        if (p == null) {
            System.out.println("Person not found: " + id);
            return;
        }
        persons.put(id, new Person(id, newName, newCity));
        System.out.println("Replaced person info for " + id);
    }
    public void replaceFines(String id, List<Fine> newFines) {
        if (!persons.containsKey(id)) {
            System.out.println("Person not found: " + id);
            return;
        }
        finesByPerson.put(id, new ArrayList<>(newFines));
        System.out.println("Replaced fines for " + id);
    }
}
