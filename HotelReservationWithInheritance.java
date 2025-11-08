import java.util.*;
import java.util.regex.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.io.*;

public class HotelReservationWithInheritance {

    // Base class for a person
    static class Person {
        String name, phone, email;

        Person(String name, String phone, String email) {
            this.name = name;
            this.phone = phone;
            this.email = email;
        }
    }

    // User inherits from Person
    static class User extends Person {
        String password;

        User(String name, String phone, String email, String password) {
            super(name, phone, email);
            this.password = password;
        }

        public String toString() {
            return name + "," + phone + "," + email + "," + password;
        }

        public static User fromString(String line) {
            String[] parts = line.split(",", 4);
            return new User(parts[0], parts[1], parts[2], parts[3]);
        }
    }

    private static final Scanner sc = new Scanner(System.in);
    private static final List<User> users = new ArrayList<>();
    private static final String USERS_FILE = "users.txt";

    public static class Login {
        public static boolean registerUser() {
            String name = getValidName();
            String phone = getValidPhone();
            String email = getValidEmail();
            String password = getValidPassword();

            for (User u : users) {
                if (u.email.equals(email)) {
                    System.out.println("Email already registered. Try logging in.");
                    return false;
                }
            }

            User newUser = new User(name, phone, email, password);
            users.add(newUser);
            saveUserToFile(newUser);
            System.out.println("Registration successful!\nPlease log in.\n");
            return loginUser();
        }

        public static boolean loginUser() {
            System.out.print("Email   : ");
            String email = sc.nextLine();
            System.out.print("Password: ");
            String password = sc.nextLine();

            for (User u : users) {
                if (u.email.equals(email) && u.password.equals(password)) {
                    System.out.println("\nLogin successful! Welcome, " + u.name + ".\n");
                    return true;
                }
            }
            System.out.println("Invalid credentials.\n");
            return false;
        }

        private static String getValidName() {
            System.out.print("Name  : ");
            String in = sc.nextLine().trim();
            return in.isEmpty() ? getValidName() : in;
        }

        private static String getValidPhone() {
            System.out.print("Phone (10 digits): ");
            String in = sc.nextLine();
            return in.matches("\\d{10}") ? in : getValidPhone();
        }

        private static String getValidEmail() {
            System.out.print("Gmail address   : ");
            String in = sc.nextLine();
            return in.matches("^[\\w.-]+@gmail\\.com$") ? in : getValidEmail();
        }

        private static String getValidPassword() {
            System.out.print("Password (≥6, 1 upper, 1 digit): ");
            String in = sc.nextLine();
            return in.matches("^(?=.*[A-Z])(?=.*\\d).{6,}$") ? in : getValidPassword();
        }
    }

    // (The rest of the code remains unchanged)
    // It includes BSTNode, RoomBST, RoomAvailability, and main() logic

    // Continue with RoomAvailability and other classes...

     public static class BSTNode {
        RoomAvailability.Room room;
        BSTNode left, right;

        BSTNode(RoomAvailability.Room room) {
            this.room = room;
        }
    }

    public static class RoomBST {
        private BSTNode root;

        public void insert(RoomAvailability.Room room) {
            root = insertRec(root, room);
        }

        private BSTNode insertRec(BSTNode node, RoomAvailability.Room room) {
            if (node == null) return new BSTNode(room);
            if (room.number < node.room.number) node.left = insertRec(node.left, room);
            else node.right = insertRec(node.right, room);
            return node;
        }

        public RoomAvailability.Room search(int roomNumber) {
            return searchRec(root, roomNumber);
        }

        private RoomAvailability.Room searchRec(BSTNode node, int roomNumber) {
            if (node == null) return null;
            if (roomNumber == node.room.number) return node.room;
            return roomNumber < node.room.number ? searchRec(node.left, roomNumber) : searchRec(node.right, roomNumber);
        }

        public void inOrderTraversal(List<RoomAvailability.Room> list) {
            inOrderRec(root, list);
        }

        private void inOrderRec(BSTNode node, List<RoomAvailability.Room> list) {
            if (node != null) {
                inOrderRec(node.left, list);
                list.add(node.room);
                inOrderRec(node.right, list);
            }
        }
    }

    public static class RoomAvailability {

        public static class Room {
            final int number;
            final String name;
            final List<LocalDate> booked = new ArrayList<>();
            final Queue<Booking> bookingQueue = new LinkedList<>();

            Room(int n, String nm) {
                number = n;
                name = nm;
            }

            boolean isFree(LocalDate d) {
                return !booked.contains(d);
            }

            void book(LocalDate d) {
                booked.add(d);
            }

            void cancel(LocalDate d) {
                booked.remove(d);
            }
        }

        public static class Booking {
            int roomNumber;
            LocalDate date;

            Booking(int roomNumber, LocalDate date) {
                this.roomNumber = roomNumber;
                this.date = date;
            }

            public String toString() {
                return roomNumber + "," + date;
            }

            public static Booking fromString(String line) {
                String[] parts = line.split(",", 2);
                return new Booking(Integer.parseInt(parts[0]), LocalDate.parse(parts[1]));
            }
        }

        public static class Availability {
            private final List<Booking> bookings = new ArrayList<>();
            private static final String BOOKINGS_FILE = "bookings.txt";
            RoomBST roomBST = new RoomBST();

            public Availability() {
                // Add rooms (unchanged)
                addRoom(new Room(101, "Double Room-King"));
                addRoom(new Room(102, "Double Room-Twin"));
                addRoom(new Room(103, "Double Room-King"));
                addRoom(new Room(104, "Double Room-Twin"));
                addRoom(new Room(201, "Single Room"));
                addRoom(new Room(202, "Single Room"));
                addRoom(new Room(203, "Single Room"));
                addRoom(new Room(204, "Single Room"));
                addRoom(new Room(301, "Junior Suite"));
                addRoom(new Room(302, "Junior Suite"));
                addRoom(new Room(401, "Royal Suite"));
            }

            private void addRoom(Room r) {
                roomBST.insert(r);
            }

            public void showAllRooms() {
                List<Room> all = new ArrayList<>();
                roomBST.inOrderTraversal(all);
                System.out.println("All Rooms:");
                for (Room r : all) {
                    System.out.printf("  %d  -  %s%n", r.number, r.name);
                }
            }

           public boolean cancelBooking(int roomNo, LocalDate date) {
    boolean removed = bookings.removeIf(b -> b.roomNumber == roomNo && b.date.equals(date));
    if (removed) {
        Room room = roomBST.search(roomNo);
        if (room != null) {
            room.cancel(date);

            // Process next queued booking
            while (!room.bookingQueue.isEmpty()) {
                Booking next = room.bookingQueue.peek(); // Look at head
                if (room.isFree(next.date)) {
                    room.book(next.date);
                    bookings.add(next);
                    room.bookingQueue.poll(); // Remove from queue
                    System.out.println("Auto-booked room " + roomNo + " on " + next.date + " from queue.");
                } else {
                    break; // Stop if the date is still not free
                }
            }
        }
        saveAllBookingsToFile();
        return true;
    }
    return false;
}

            public void loadBookingsFromFile() {
                try (Scanner fileScanner = new Scanner(new File(BOOKINGS_FILE))) {
                    while (fileScanner.hasNextLine()) {
                        Booking b = Booking.fromString(fileScanner.nextLine());
                        Room r = roomBST.search(b.roomNumber);
                        if (r != null) {
                            r.book(b.date);
                            bookings.add(b);
                        }
                    }
                } catch (Exception e) {
                    // ignore
                }
            }

            private void saveAllBookingsToFile() {
                try (PrintWriter pw = new PrintWriter(BOOKINGS_FILE)) {
                    for (Booking b : bookings) {
                        pw.println(b.toString());
                    }
                } catch (Exception e) {
                    System.out.println("Failed to save bookings.");
                }
            }

            public boolean isRoomAvailableAllDays(int roomNo, LocalDate checkIn, LocalDate checkOut) {
                Room room = roomBST.search(roomNo);
                if (room == null) return false;
                for (LocalDate d = checkIn; !d.isAfter(checkOut.minusDays(1)); d = d.plusDays(1)) {
                    if (!room.isFree(d)) return false;
                }
                return true;
            }

            public boolean bookRoom(int roomNo, LocalDate checkIn, LocalDate checkOut) {
    Room room = roomBST.search(roomNo);
    if (room == null) return false;

    for (LocalDate d = checkIn; !d.isAfter(checkOut.minusDays(1)); d = d.plusDays(1)) {
        if (!room.isFree(d)) {
            // Room is not free, add to queue instead
            for (LocalDate date = checkIn; !date.isAfter(checkOut.minusDays(1)); date = date.plusDays(1)) {
                room.bookingQueue.add(new Booking(roomNo, date));
            }
            System.out.println("Room is currently booked. Your request has been added to the waiting queue.");
            return false;
        }
    }

    // Book directly
    for (LocalDate d = checkIn; !d.isAfter(checkOut.minusDays(1)); d = d.plusDays(1)) {
        room.book(d);
        bookings.add(new Booking(roomNo, d));
    }

    saveAllBookingsToFile();
    return true;
}


            public Room getRoomByNumber(int num) {
                return roomBST.search(num);
            }

            public void suggestByOccupancy(int adults, int kids) {
                int total = adults + kids;
                if (total == 1)
                    System.out.println("Suggested: Single Room");
                else if (total == 2)
                    System.out.println("Suggested: Double Room (King or Twin)");
                else if (total <= 3)
                    System.out.println("Suggested: Junior Suite");
                else if (total <= 4)
                    System.out.println("Suggested: Royal Suite");
                else
                    System.out.println("Please contact reception for custom arrangements.");
            }

            public double calculateBill(String roomType, int nights) {
                double rate = 0, gst = 0;
                switch (roomType.toLowerCase()) {
                    case "single room": rate = 3800; gst = 0.12; break;
                    case "double room-twin": rate = 5200; gst = 0.12; break;
                    case "double room-king": rate = 5000; gst = 0.12; break;
                    case "junior suite": rate = 6000; gst = 0.12; break;
                    case "royal suite": rate = 7500; gst = 0.18; break;
                }
                double base = rate * nights;
                double gstAmount = base * gst;
                double total = base + gstAmount;
                System.out.printf("Base Amount: Rs. %.2f\nGST: Rs. %.2f\nTotal Bill: Rs. %.2f\n", base, gstAmount, total);
                return total;
            }
        }
    }
   

    // Helper methods for file handling



    private static void loadUsersFromFile() {
        try (Scanner s = new Scanner(new File(USERS_FILE))) {
            while (s.hasNextLine()) {
                users.add(User.fromString(s.nextLine()));
            }
        } catch (Exception e) {}
    }

    private static void saveUserToFile(User user) {
        try (FileWriter fw = new FileWriter(USERS_FILE, true)) {
            fw.write(user.toString() + "\n");
        } catch (Exception e) {
            System.out.println("Failed to save user.");
        }
    }

    // main() method is already well-structured
    public static void main(String[] args) {
         loadUsersFromFile();
        while (true) {
            System.out.println("==== Hotel Reservation ====");
            System.out.println("1. Register  2. Login  3. Exit");
            String c = sc.nextLine();
            boolean ok = false;
            switch (c) {
                case "1": ok = Login.registerUser(); break;
                case "2": ok = Login.loginUser();    break;
                case "3": System.out.println("Good-bye!"); return;
                default:  System.out.println("Invalid option.\n");
            }
            if (ok) break;
        }

        RoomAvailability.Availability avail = new RoomAvailability.Availability();
        avail.loadBookingsFromFile();
        avail.showAllRooms();

        System.out.print("\nDo you want to (1) Book or (2) Cancel? ");
        String action = sc.nextLine().trim();

        if (action.equals("2")) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            System.out.print("Enter room number to cancel: ");
            int rn = sc.nextInt(); sc.nextLine();
            System.out.print("Enter booking date (dd-MM-yyyy): ");
            LocalDate date = LocalDate.parse(sc.nextLine(), fmt);
            if (avail.cancelBooking(rn, date)) {
                System.out.println("Booking cancelled. ₹75 fine applied.");
            } else {
                System.out.println("No booking found. ₹50 fine applied.");
            }
            System.out.print("Do you still want to book a room? (yes/no): ");
            if (!sc.nextLine().equalsIgnoreCase("yes")) return;
        }

        System.out.print("\nAdults: ");
        int adults = sc.nextInt();
        System.out.print("Kids  : ");
        int kids = sc.nextInt();
        sc.nextLine();
        avail.suggestByOccupancy(adults, kids);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate checkIn, checkOut;
        while (true) {
            try {
                System.out.print("Check-in date (dd-MM-yyyy): ");
                checkIn = LocalDate.parse(sc.nextLine(), fmt);
                System.out.print("Check-out date (dd-MM-yyyy): ");
                checkOut = LocalDate.parse(sc.nextLine(), fmt);
                if (!checkOut.isAfter(checkIn)) throw new Exception();
                break;
            } catch (Exception e) {
                System.out.println("Invalid dates. Try again.");
            }
        }

        System.out.println("\nAvailable rooms from " + checkIn + " to " + checkOut.minusDays(1) + ":");
        List<RoomAvailability.Room> allRooms = new ArrayList<>();
        avail.roomBST.inOrderTraversal(allRooms);
        for (RoomAvailability.Room r : allRooms) {
            if (avail.isRoomAvailableAllDays(r.number, checkIn, checkOut)) {
                System.out.printf("  %d  -  %s%n", r.number, r.name);
            }
        }

        System.out.print("Select room number: ");
        int rn = sc.nextInt();
        sc.nextLine();

        if (avail.isRoomAvailableAllDays(rn, checkIn, checkOut)) {
            avail.bookRoom(rn, checkIn, checkOut);
            RoomAvailability.Room bookedRoom = avail.getRoomByNumber(rn);
            int nights = (int) (checkOut.toEpochDay() - checkIn.toEpochDay());
            avail.calculateBill(bookedRoom.name, nights);
        } else {
            System.out.println("Room not available for the entire stay.");
        }

        sc.close();
    }
    }

