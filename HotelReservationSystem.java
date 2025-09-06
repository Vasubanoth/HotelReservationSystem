import java.sql.*;
import java.util.Scanner;

public class HotelReservationSystem {
    private static final String url = "jdbc:mysql://localhost:3306/hotelreservationsystem";
    private static final String userName = "root";
    private static final String password = "Iitbhu@vasu123";
    private static final String TABLE_NAME = "visitors"; // Table name

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found: " + e.getMessage());
            return;
        }

        try (Connection con = DriverManager.getConnection(url, userName, password);
             Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println();
                System.out.println("Welcome to our hotel! Please choose an option:");
                System.out.println("1. Reserve a room");
                System.out.println("2. Update reservation");
                System.out.println("3. Delete reservation");
                System.out.println("4. Get your room number");
                System.out.println("5. View reservations");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume the newline character

                switch (choice) {
                    case 1:
                        reserveRoom(con, scanner);
                        break;
                    case 2:
                        updateReservation(con, scanner);
                        break;
                    case 3:
                        deleteReservation(con, scanner);
                        break;
                    case 4:
                        getRoomNumber(con, scanner);
                        break;
                    case 5:
                        viewReservations(con);
                        break;
                    case 6:
                        exit();
                        return;
                    default:
                        System.out.println("Invalid choice. Please choose a number between 1 and 6.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Program interrupted: " + e.getMessage());
        }
    }

    private static void exit() throws InterruptedException {
        System.out.print("Exiting the system");
        for (int i = 0; i < 5; i++) {
            System.out.print(".");
            Thread.sleep(450);
        }
        System.out.println();
        System.out.println("Thank you for visiting!");
    }

    private static void reserveRoom(Connection con, Scanner scanner) {
        try {
            System.out.print("Enter your name: ");
            String guestName = scanner.nextLine();
            System.out.print("Enter room number: ");
            int roomNo = scanner.nextInt();
            scanner.nextLine(); // Consume the newline character
            System.out.print("Enter your mobile number: ");
            String mobNum = scanner.nextLine();

            // Validate mobile number
            if (!mobNum.matches("\\d{10}")) {
                System.out.println("Invalid mobile number. Please enter a 10-digit number.");
                return;
            }

            String sql = "INSERT INTO " + TABLE_NAME + " (guestName, roomNo, mobNum) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, guestName);
                pstmt.setInt(2, roomNo);
                pstmt.setString(3, mobNum);

                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    System.out.println("Reservation successful!");
                } else {
                    System.out.println("Reservation failed.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error during reservation: " + e.getMessage());
        }
    }

    private static void updateReservation(Connection con, Scanner scanner) {
        try {
            System.out.print("Enter the guest ID to update: ");
            int guestId = scanner.nextInt();
            scanner.nextLine(); // Consume the newline character

            if (!reservationExists(con, guestId)) {
                System.out.println("No reservation found for the provided ID.");
                return;
            }

            System.out.print("Enter your name: ");
            String newGuestName = scanner.nextLine();
            System.out.print("Enter room number: ");
            int newRoomNo = scanner.nextInt();
            scanner.nextLine(); // Consume the newline character
            System.out.print("Enter your mobile number: ");
            String newMobNum = scanner.nextLine();

            String sql = "UPDATE " + TABLE_NAME + " SET guestName = ?, roomNo = ?, mobNum = ? WHERE guestId = ?";
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setString(1, newGuestName);
                pstmt.setInt(2, newRoomNo);
                pstmt.setString(3, newMobNum);
                pstmt.setInt(4, guestId);

                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    System.out.println("Reservation updated successfully!");
                } else {
                    System.out.println("Reservation update failed.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating reservation: " + e.getMessage());
        }
    }

    private static void deleteReservation(Connection con, Scanner scanner) {
        try {
            System.out.print("Enter the guest ID to delete: ");
            int guestId = scanner.nextInt();
            scanner.nextLine(); // Consume the newline character

            if (!reservationExists(con, guestId)) {
                System.out.println("No reservation found for the provided ID.");
                return;
            }

            String sql = "DELETE FROM " + TABLE_NAME + " WHERE guestId = ?";
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setInt(1, guestId);

                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    System.out.println("Reservation deleted successfully!");
                } else {
                    System.out.println("Reservation deletion failed.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error deleting reservation: " + e.getMessage());
        }
    }

    private static void getRoomNumber(Connection con, Scanner scanner) {
        try {
            System.out.print("Enter the reservation ID: ");
            int guestId = scanner.nextInt();
            scanner.nextLine(); // Consume the newline character

            String sql = "SELECT roomNo FROM " + TABLE_NAME + " WHERE guestId = ?";
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setInt(1, guestId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        int roomNo = rs.getInt("roomNo");
                        System.out.println("Room number for reservation ID " + guestId + " is " + roomNo);
                    } else {
                        System.out.println("No reservation found for the provided ID.");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching room number: " + e.getMessage());
        }
    }

    private static void viewReservations(Connection con) {
        try {
            String sql = "SELECT guestId, guestName, roomNo, mobNum, dateAndTime FROM " + TABLE_NAME;
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                boolean hasReservations = false;
                while (rs.next()) {
                    hasReservations = true;
                    int id = rs.getInt("guestId");
                    String name = rs.getString("guestName");
                    int roomNo = rs.getInt("roomNo");
                    String mobNo = rs.getString("mobNum");
                    String timeAndDate = rs.getTimestamp("dateAndTime").toString();

                    System.out.println();
                    System.out.println("Guest ID: " + id);
                    System.out.println("Name: " + name);
                    System.out.println("Room Number: " + roomNo);
                    System.out.println("Mobile Number: " + mobNo);
                    System.out.println("Date and Time: " + timeAndDate);
                    System.out.println();
                }
                if (!hasReservations) {
                    System.out.println("No reservations found.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error viewing reservations: " + e.getMessage());
        }
    }

    private static boolean reservationExists(Connection con, int guestId) {
        try {
            String sql = "SELECT guestId FROM " + TABLE_NAME + " WHERE guestId = ?";
            try (PreparedStatement pstmt = con.prepareStatement(sql)) {
                pstmt.setInt(1, guestId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking reservation existence: " + e.getMessage());
            return false;
        }
    }
}