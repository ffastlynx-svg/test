class Engine {
    private int power;
    public Engine(int power) { this.power = power; }
    public int getPower() { return power; }
}
class Passenger {
    private String name;
    public Passenger(String name) { this.name = name; }
    public String getName() { return name; }
}
class Car {
    private String model;
    private Engine engine;
    private Passenger passenger1;
    private Passenger passenger2;
    public Car(String model, Engine engine) { this.model = model; this.engine = engine; }
    public void addPassenger(Passenger passenger) {
        if (passenger == null || passenger == passenger1 || passenger == passenger2) return;
        if (passenger1 == null) passenger1 = passenger;
        else if (passenger2 == null) passenger2 = passenger;
        else System.out.println("Нет свободных мест");
    }
    public void removePassenger(Passenger passenger) {
        if (passenger == null) return;
        if (passenger1 == passenger) passenger1 = null;
        else if (passenger2 == passenger) passenger2 = null;
    }
    public void displayInfo() {
        System.out.println(model + ", мощность: " + engine.getPower() + " л.с.");
        System.out.println("Место 1: " + (passenger1 == null ? "свободно" : passenger1.getName()));
        System.out.println("Место 2: " + (passenger2 == null ? "свободно" : passenger2.getName()));
    }
}
public class Main {
    public static void main(String[] args) {
        Car car = new Car("Lada Vesta", new Engine(106));
        Passenger a = new Passenger("Анна"), b = new Passenger("Иван"), c = new Passenger("Олег");
        car.addPassenger(a); car.addPassenger(b); car.addPassenger(c);
        car.displayInfo();
        car.removePassenger(a); car.addPassenger(c);
        System.out.println("После замены пассажира:"); car.displayInfo();
    }
}
