import java.sql.*;
import java.util.Scanner;

public class HotelManagementSystem {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con == null) {
            System.out.println("Database connection failed!");
            return;
        }

        System.out.println("====================================");
        System.out.println("     HOTEL MANAGEMENT SYSTEM");
        System.out.println("====================================");

        while (true) {

            System.out.println("\n----------- MAIN MENU -----------");
            System.out.println("1. Add Room");
            System.out.println("2. View Rooms");
            System.out.println("3. Add Guest");
            System.out.println("4. View Guests");
            System.out.println("5. Book Room");
            System.out.println("6. View Bookings");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    addRoom(con);
                    break;

                case 2:
                    viewRooms(con);
                    break;

                case 3:
                    addGuest(con);
                    break;

                case 4:
                    viewGuests(con);
                    break;

                case 5:
                    bookRoom(con);
                    break;

                case 6:
                    viewBookings(con);
                    break;

                case 7:
                    System.out.println("Thank you for using Hotel Management System!");
                    try {
                        con.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ================= ADD ROOM =================

    static void addRoom(Connection con) {

        try {

            System.out.print("Enter room number: ");
            int roomNumber = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter room type (Single/Double/Deluxe): ");
            String roomType = sc.nextLine();

            System.out.print("Enter room price: ");
            double price = sc.nextDouble();
            sc.nextLine();

            String sql = "INSERT INTO rooms " +
                    "(room_number, room_type, price) VALUES (?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, roomNumber);
            ps.setString(2, roomType);
            ps.setDouble(3, price);

            ps.executeUpdate();

            System.out.println("Room added successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding room!");
            e.printStackTrace();
        }
    }

    // ================= VIEW ROOMS =================

    static void viewRooms(Connection con) {

        try {

            String sql = "SELECT * FROM rooms";

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n========== ROOMS ==========");

            System.out.printf(
                    "%-10s %-15s %-15s %-15s%n",
                    "ID", "Room No.", "Room Type", "Price"
            );

            while (rs.next()) {

                System.out.printf(
                        "%-10d %-15d %-15s %-15.2f%n",
                        rs.getInt("room_id"),
                        rs.getInt("room_number"),
                        rs.getString("room_type"),
                        rs.getDouble("price")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ================= ADD GUEST =================

    static void addGuest(Connection con) {

        try {

            System.out.print("Enter guest name: ");
            String name = sc.nextLine();

            System.out.print("Enter phone: ");
            String phone = sc.nextLine();

            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Enter address: ");
            String address = sc.nextLine();

            String sql = "INSERT INTO guests " +
                    "(name, phone, email, address) VALUES (?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, address);

            ps.executeUpdate();

            System.out.println("Guest added successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding guest!");
            e.printStackTrace();
        }
    }

    // ================= VIEW GUESTS =================

    static void viewGuests(Connection con) {

        try {

            String sql = "SELECT * FROM guests";

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n========== GUESTS ==========");

            System.out.printf(
                    "%-10s %-20s %-15s %-25s%n",
                    "ID", "Name", "Phone", "Email"
            );

            while (rs.next()) {

                System.out.printf(
                        "%-10d %-20s %-15s %-25s%n",
                        rs.getInt("guest_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ================= BOOK ROOM =================

    static void bookRoom(Connection con) {

        try {

            System.out.print("Enter guest ID: ");
            int guestId = sc.nextInt();

            System.out.print("Enter room ID: ");
            int roomId = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter check-in date (YYYY-MM-DD): ");
            String checkIn = sc.nextLine();

            System.out.print("Enter check-out date (YYYY-MM-DD): ");
            String checkOut = sc.nextLine();

            System.out.print("Enter total amount: ");
            double totalAmount = sc.nextDouble();
            sc.nextLine();

            String sql = "INSERT INTO bookings " +
                    "(guest_id, room_id, check_in, check_out, total_amount) " +
                    "VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, guestId);
            ps.setInt(2, roomId);
            ps.setDate(3, Date.valueOf(checkIn));
            ps.setDate(4, Date.valueOf(checkOut));
            ps.setDouble(5, totalAmount);

            ps.executeUpdate();

            // Update room status
            String updateRoom =
                    "UPDATE rooms SET status = 'Booked' WHERE room_id = ?";

            PreparedStatement ps2 = con.prepareStatement(updateRoom);
            ps2.setInt(1, roomId);
            ps2.executeUpdate();

            System.out.println("Room booked successfully!");

        } catch (SQLException e) {
            System.out.println("Error booking room!");
            e.printStackTrace();

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date format!");
        }
    }

    // ================= VIEW BOOKINGS =================

    static void viewBookings(Connection con) {

        try {

            String sql =
                    "SELECT b.booking_id, " +
                    "g.name AS guest_name, " +
                    "g.phone, " +
                    "r.room_number, " +
                    "r.room_type, " +
                    "r.price, " +
                    "b.check_in, " +
                    "b.check_out, " +
                    "b.total_amount, " +
                    "b.status " +
                    "FROM bookings b " +
                    "JOIN guests g ON b.guest_id = g.guest_id " +
                    "JOIN rooms r ON b.room_id = r.room_id";

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n========== BOOKINGS ==========");

            while (rs.next()) {

                System.out.println("--------------------------------------");

                System.out.println(
                        "Booking ID   : " + rs.getInt("booking_id")
                );

                System.out.println(
                        "Guest Name   : " + rs.getString("guest_name")
                );

                System.out.println(
                        "Phone        : " + rs.getString("phone")
                );

                System.out.println(
                        "Room Number  : " + rs.getInt("room_number")
                );

                System.out.println(
                        "Room Type    : " + rs.getString("room_type")
                );

                System.out.println(
                        "Price        : " + rs.getDouble("price")
                );

                System.out.println(
                        "Check-in     : " + rs.getDate("check_in")
                );

                System.out.println(
                        "Check-out    : " + rs.getDate("check_out")
                );

                System.out.println(
                        "Total Amount : " + rs.getDouble("total_amount")
                );

                System.out.println(
                        "Status       : " + rs.getString("status")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}