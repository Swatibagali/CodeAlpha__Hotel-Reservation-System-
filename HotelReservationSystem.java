import java.io.*;
import java.util.*;

// Room categories
enum RoomType { STANDARD, DELUXE, SUITE }

// Room class
class Room implements Serializable {
    int roomNumber;
    RoomType type;
    boolean available = true;

    public Room(int number, RoomType type) {
        this.roomNumber = number;
        this.type = type;
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ") - " + (available ? "Available" : "Booked");
    }
}

// Reservation class
class Reservation implements Serializable {
    String bookingId;
    String customerName;
    Room room;

    public Reservation(String id, String name, Room room) {
        this.bookingId = id;
        this.customerName = name;
        this.room = room;
    }

    @Override
    public String toString() {
        return "BookingID: " + bookingId + " | Name: " + customerName +
               " | Room: " + room.roomNumber + " (" + room.type + ")";
    }
}

// Hotel class (main logic)
class Hotel implements Serializable {
    List<Room> rooms = new ArrayList<>();
    Map<String, Reservation> reservations = new HashMap<>();

    public Hotel() {
        // Predefined rooms
        rooms.add(new Room(101, RoomType.STANDARD));
        rooms.add(new Room(102, RoomType.DELUXE));
        rooms.add(new Room(103, RoomType.SUITE));
        rooms.add(new Room(104, RoomType.STANDARD));
        rooms.add(new Room(105, RoomType.DELUXE));
    }

    // Search available rooms
    public void searchRooms(RoomType type) {
        System.out.println("Available " + type + " rooms:");
        for (Room r : rooms) {
            if (r.type == type && r.available) {
                System.out.println(r);
            }
        }
    }

    // Book room
    public String bookRoom(String customerName, RoomType type) {
        for (Room r : rooms) {
            if (r.type == type && r.available) {
                r.available = false;
                String bookingId = UUID.randomUUID().toString().substring(0, 6);
                Reservation res = new Reservation(bookingId, customerName, r);
                reservations.put(bookingId, res);
                simulatePayment(customerName, r);
                return bookingId;
            }
        }
        return null;
    }

    // Cancel reservation
    public boolean cancelBooking(String bookingId) {
        Reservation res = reservations.remove(bookingId);
        if (res != null) {
            res.room.available = true;
            return true;
        }
        return false;
    }

    // Show all reservations
    public void viewBookings() {
        if (reservations.isEmpty()) {
            System.out.println("No active bookings.");
            return;
        }
        for (Reservation r : reservations.values()) {
            System.out.println(r);
        }
    }

    // Payment simulation
    private void simulatePayment(String customer, Room room) {
        System.out.println("Processing payment for " + customer + "...");
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        System.out.println("Payment successful for Room " + room.roomNumber + "!");
    }
}

// Main class
public class HotelReservationSystem {
    private static final String STORE_FILE = "hotel_data.ser";

    public static void main(String[] args) {
        Hotel hotel = loadData();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Hotel Reservation Menu ---");
            System.out.println("1. Search Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View All Bookings");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter type (STANDARD/DELUXE/SUITE): ");
                    RoomType type = RoomType.valueOf(sc.next().toUpperCase());
                    hotel.searchRooms(type);
                }
                case 2 -> {
                    System.out.print("Your Name: ");
                    String name = sc.nextLine();
                    System.out.print("Room Type (STANDARD/DELUXE/SUITE): ");
                    RoomType type = RoomType.valueOf(sc.next().toUpperCase());
                    String bookingId = hotel.bookRoom(name, type);
                    if (bookingId != null)
                        System.out.println("Booking successful! Your ID: " + bookingId);
                    else
                        System.out.println("No rooms available for that type.");
                }
                case 3 -> {
                    System.out.print("Enter Booking ID to cancel: ");
                    String id = sc.nextLine();
                    if (hotel.cancelBooking(id))
                        System.out.println("Booking canceled.");
                    else
                        System.out.println("Invalid Booking ID.");
                }
                case 4 -> hotel.viewBookings();
                case 5 -> {
                    saveData(hotel);
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // Save/load hotel data
    private static void saveData(Hotel hotel) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STORE_FILE))) {
            oos.writeObject(hotel);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Hotel loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(STORE_FILE))) {
            return (Hotel) ois.readObject();
        } catch (Exception e) {
            return new Hotel(); // start fresh if no file
        }
    }
}
