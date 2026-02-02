public class Person {
    String id;
    String name;
    String city;
    public Person(String id, String name, String city) {
        this.id = id;
        this.name = name;
        this.city = city;
    }
    @Override
    public String toString() {
        return "Person{id='" + id + "', name='" + name + "', city='" + city + "'}";
    }
}
