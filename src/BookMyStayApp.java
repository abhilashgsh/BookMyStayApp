import java.io.*;
import java.util.*;

/**
 * Hotel Booking Management System
 * Version: 12.0
 * Demonstrates Core Java + Data Structures (UC1 → UC12)
 * @author Abhilash
 */
public class BookMyStayApp {

    // ========================= UC2: ROOM MODEL =========================
    static abstract class Room {
        String type;
        int price;

        Room(String type, int price) {
            this.type = type;
            this.price = price;
        }

        abstract void display();
    }

    static class SingleRoom extends Room {
        SingleRoom() { super("Single", 1000); }
        void display() { System.out.println("Single Room - ₹" + price); }
    }

    static class DoubleRoom extends Room {
        DoubleRoom() { super("Double", 2000); }
        void display() { System.out.println("Double Room - ₹" + price); }
    }

    static class SuiteRoom extends Room {
        SuiteRoom() { super("Suite", 5000); }
        void display() { System.out.println("Suite Room - ₹" + price); }
    }

    // ========================= UC3: INVENTORY =========================
    static class Inventory {
        HashMap<String, Integer> rooms = new HashMap<>();

        Inventory() {
            rooms.put("Single", 3);
            rooms.put("Double", 2);
            rooms.put("Suite", 1);
        }

        int getAvailability(String type) {
            return rooms.getOrDefault(type, 0);
        }

        void update(String type, int count) {
            rooms.put(type, count);
        }

        void display() {
            System.out.println("\nInventory:");
            for (String key : rooms.keySet()) {
                System.out.println(key + " -> " + rooms.get(key));
            }
        }
    }

    // ========================= UC5: RESERVATION =========================
    static class Reservation {
        String guestName;
        String roomType;

        Reservation(String guestName, String roomType) {
            this.guestName = guestName;
            this.roomType = roomType;
        }
    }

    // ========================= UC6: BOOKING SERVICE =========================
    static class BookingService {
        Set<String> allocatedRooms = new HashSet<>();
        HashMap<String, Set<String>> roomMap = new HashMap<>();
        int idCounter = 1;

        String allocate(Reservation r, Inventory inv) throws Exception {
            if (inv.getAvailability(r.roomType) <= 0)
                throw new Exception("No rooms available");

            String roomId = r.roomType + "-" + idCounter++;

            allocatedRooms.add(roomId);
            roomMap.putIfAbsent(r.roomType, new HashSet<>());
            roomMap.get(r.roomType).add(roomId);

            inv.update(r.roomType, inv.getAvailability(r.roomType) - 1);

            return roomId;
        }
    }

    // ========================= UC7: ADD-ON =========================
    static class Service {
        String name;
        int cost;

        Service(String name, int cost) {
            this.name = name;
            this.cost = cost;
        }
    }

    static class AddOnManager {
        HashMap<String, List<Service>> map = new HashMap<>();

        void addService(String bookingId, Service s) {
            map.putIfAbsent(bookingId, new ArrayList<>());
            map.get(bookingId).add(s);
        }

        int getTotal(String bookingId) {
            int total = 0;
            if (map.containsKey(bookingId)) {
                for (Service s : map.get(bookingId))
                    total += s.cost;
            }
            return total;
        }
    }

    // ========================= UC8: HISTORY =========================
    static class BookingHistory {
        List<String> history = new ArrayList<>();

        void add(String record) {
            history.add(record);
        }

        void show() {
            System.out.println("\nBooking History:");
            for (String s : history)
                System.out.println(s);
        }
    }

    // ========================= UC10: CANCELLATION =========================
    static class CancellationService {
        Stack<String> rollback = new Stack<>();

        void cancel(String roomId, String type, Inventory inv) {
            rollback.push(roomId);
            inv.update(type, inv.getAvailability(type) + 1);
            System.out.println("Cancelled: " + roomId);
        }
    }

    // ========================= UC12: PERSISTENCE =========================
    static void saveData(Inventory inv) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("data.ser"))) {
            oos.writeObject(inv.rooms);
        } catch (Exception e) {
            System.out.println("Save Error");
        }
    }

    static void loadData(Inventory inv) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("data.ser"))) {
            inv.rooms = (HashMap<String, Integer>) ois.readObject();
        } catch (Exception e) {
            System.out.println("No previous data found");
        }
    }

    // ========================= UC11: THREAD =========================
    static class BookingThread extends Thread {
        Queue<Reservation> queue;
        Inventory inv;
        BookingService bs;

        BookingThread(Queue<Reservation> q, Inventory i, BookingService b) {
            queue = q;
            inv = i;
            bs = b;
        }

        public void run() {
            synchronized (queue) {
                if (!queue.isEmpty()) {
                    Reservation r = queue.poll();
                    try {
                        String id = bs.allocate(r, inv);
                        System.out.println("Allocated: " + id);
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
        }
    }

    // ========================= MAIN =========================
    public static void main(String[] args) {

        // UC1: Welcome
        System.out.println("=== Book My Stay App v12.0 ===");

        // UC2
        Room r1 = new SingleRoom();
        Room r2 = new DoubleRoom();
        Room r3 = new SuiteRoom();

        r1.display();
        r2.display();
        r3.display();

        // UC3
        Inventory inv = new Inventory();
        loadData(inv);
        inv.display();

        // UC4: Search
        System.out.println("\nAvailable Rooms:");
        if (inv.getAvailability("Single") > 0) r1.display();
        if (inv.getAvailability("Double") > 0) r2.display();
        if (inv.getAvailability("Suite") > 0) r3.display();

        // UC5: Queue
        Queue<Reservation> queue = new LinkedList<>();
        queue.add(new Reservation("A", "Single"));
        queue.add(new Reservation("B", "Double"));

        // UC6
        BookingService bs = new BookingService();
        BookingHistory history = new BookingHistory();

        while (!queue.isEmpty()) {
            Reservation res = queue.poll();
            try {
                String id = bs.allocate(res, inv);
                System.out.println("Booked: " + id);
                history.add(res.guestName + " -> " + id);
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }

        // UC7
        AddOnManager addOn = new AddOnManager();
        addOn.addService("Single-1", new Service("Food", 500));
        System.out.println("Add-on cost: " + addOn.getTotal("Single-1"));

        // UC8
        history.show();

        // UC10
        CancellationService cs = new CancellationService();
        cs.cancel("Single-1", "Single", inv);

        // UC11
        Queue<Reservation> q2 = new LinkedList<>();
        q2.add(new Reservation("C", "Single"));
        q2.add(new Reservation("D", "Single"));

        BookingThread t1 = new BookingThread(q2, inv, bs);
        BookingThread t2 = new BookingThread(q2, inv, bs);

        t1.start();
        t2.start();

        // UC12
        saveData(inv);
    }
}
