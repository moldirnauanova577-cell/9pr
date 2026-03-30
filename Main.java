import java.util.ArrayList;
import java.util.List;

class RoomBookingSystem {
    public void bookRoom() { System.out.println("Room: Booked"); }
    public void checkAvailability() { System.out.println("Room: Available"); }
    public void cancelBooking() { System.out.println("Room: Booking canceled"); }
}

class RestaurantSystem {
    public void reserveTable() { System.out.println("Restaurant: Table reserved"); }
    public void orderFood() { System.out.println("Restaurant: Food ordered"); }
    public void callTaxi() { System.out.println("Taxi: Called to restaurant"); }
}

class EventManagementSystem {
    public void reserveHall() { System.out.println("Event: Hall reserved"); }
    public void orderEquipment() { System.out.println("Event: Equipment ordered"); }
}

class CleaningService {
    public void scheduleCleaning() { System.out.println("Cleaning: Scheduled"); }
    public void performCleaning() { System.out.println("Cleaning: Performed"); }
}

class HotelFacade {
    private RoomBookingSystem rooms;
    private RestaurantSystem restaurant;
    private EventManagementSystem events;
    private CleaningService cleaning;

    public HotelFacade() {
        this.rooms = new RoomBookingSystem();
        this.restaurant = new RestaurantSystem();
        this.events = new EventManagementSystem();
        this.cleaning = new CleaningService();
    }

    public void bookFullService() {
        System.out.println("\n--- Scenario: Room + Food + Cleaning ---");
        rooms.bookRoom();
        restaurant.orderFood();
        cleaning.scheduleCleaning();
    }

    public void organizeEvent() {
        System.out.println("\n--- Scenario: Event + Rooms + Equipment ---");
        events.reserveHall();
        events.orderEquipment();
        rooms.bookRoom();
    }

    public void reserveTableWithTaxi() {
        System.out.println("\n--- Scenario: Table + Taxi ---");
        restaurant.reserveTable();
        restaurant.callTaxi();
    }

    public void requestCleaning() {
        System.out.println("\n--- Service: On-demand cleaning ---");
        cleaning.performCleaning();
    }

    public void cancelAll() {
        System.out.println("\n--- Service: Cancel room ---");
        rooms.cancelBooking();
    }
}

abstract class OrganizationComponent {
    protected String name;
    public OrganizationComponent(String name) { this.name = name; }
    public abstract void display(String indent);
    public abstract double getBudget();
    public abstract int getEmployeeCount();
    public abstract OrganizationComponent findEmployee(String name);
    public String getName() { return name; }
}

class Employee extends OrganizationComponent {
    private String position;
    private double salary;

    public Employee(String name, String position, double salary) {
        super(name);
        this.position = position;
        this.salary = salary;
    }

    public void setSalary(double salary) { this.salary = salary; }

    @Override
    public void display(String indent) {
        System.out.println(indent + "Employee: " + name + " (" + position + "), Salary: " + salary);
    }

    @Override
    public double getBudget() { return salary; }

    @Override
    public int getEmployeeCount() { return 1; }

    @Override
    public OrganizationComponent findEmployee(String name) {
        return this.name.equalsIgnoreCase(name) ? this : null;
    }
}

class Contractor extends OrganizationComponent {
    private double fixedFee;

    public Contractor(String name, double fixedFee) {
        super(name);
        this.fixedFee = fixedFee;
    }

    @Override
    public void display(String indent) {
        System.out.println(indent + "Contractor: " + name + " (Fixed Fee: " + fixedFee + ")");
    }

    @Override
    public double getBudget() { return 0; }

    @Override
    public int getEmployeeCount() { return 1; }

    @Override
    public OrganizationComponent findEmployee(String name) {
        return this.name.equalsIgnoreCase(name) ? this : null;
    }
}

class Department extends OrganizationComponent {
    private List<OrganizationComponent> components = new ArrayList<>();

    public Department(String name) { super(name); }

    public void add(OrganizationComponent component) { components.add(component); }

    @Override
    public void display(String indent) {
        System.out.println(indent + "Department: " + name);
        for (OrganizationComponent c : components) {
            c.display(indent + "  ");
        }
    }

    @Override
    public double getBudget() {
        double total = 0;
        for (OrganizationComponent c : components) {
            total += c.getBudget();
        }
        return total;
    }

    @Override
    public int getEmployeeCount() {
        int count = 0;
        for (OrganizationComponent c : components) {
            count += c.getEmployeeCount();
        }
        return count;
    }

    @Override
    public OrganizationComponent findEmployee(String name) {
        for (OrganizationComponent c : components) {
            OrganizationComponent found = c.findEmployee(name);
            if (found != null) return found;
        }
        return null;
    }
}

public class Main {
    public static void main(String[] args) {
        HotelFacade hotel = new HotelFacade();
        hotel.bookFullService();
        hotel.organizeEvent();
        hotel.reserveTableWithTaxi();
        hotel.requestCleaning();
        hotel.cancelAll();

        System.out.println("\n" + "=".repeat(30) + "\n");

        Department headOffice = new Department("Head Office");
        Department itDept = new Department("IT Department");

        Employee emp1 = new Employee("Alice", "Manager", 5000);
        Employee emp2 = new Employee("Bob", "Developer", 4000);
        Contractor cont1 = new Contractor("Charlie", 2000);

        headOffice.add(emp1);
        headOffice.add(itDept);
        itDept.add(emp2);
        itDept.add(cont1);

        headOffice.display("");
        System.out.println("Total Budget: " + headOffice.getBudget());
        System.out.println("Staff Count: " + headOffice.getEmployeeCount());

        System.out.println("\nSearch for 'Bob':");
        OrganizationComponent found = headOffice.findEmployee("Bob");
        if (found != null) found.display("");

        emp2.setSalary(4500);
        System.out.println("New IT Budget: " + itDept.getBudget());
    }
}