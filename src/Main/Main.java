package Main;

import Config.config;
import java.util.Scanner;

public class Main {
    
    public static void viewUsers() {
        String query = "SELECT * FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] cols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        config conf = new config();
        conf.viewRecords(query, headers, cols);
    }

    private static void approveUserAccount(Scanner sc) {
        viewUsers();
        System.out.print("Enter ID to Approve: ");
        int ids = sc.nextInt();
        String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
        new config().updateRecord(sql, "Approved", ids);
    }

    private static void addTransportation(int staffOwnerId, Scanner sc) {
        config out = new config();
        out.print("Enter transportation name: ");
        String name = sc.next();
        out.print("Enter description: ");
        String desc = sc.next();
        out.print("Enter capacity: ");
        int capacity = sc.nextInt();
        out.print("Enter price: ");
        double price = sc.nextDouble();
        String sched = java.time.LocalDate.now().toString();
        out.println("Schedule date automatically set to: " + sched);

        String sql = "INSERT INTO tbl_transportation(t_name, t_desc, capacity, price, staff_owner_id, schedule_date) VALUES (?,?,?,?,?,?)";
        config conf = new config();
        conf.addRecord(sql, name, desc, capacity, price, staffOwnerId, sched);
    }

    private static void viewBookingsArchiveAdmin() {
        String query = "SELECT b.b_id, u.u_name AS client, t.t_name, b.booking_date, b.status, b.payment_status, so.u_name AS staff " +
                "FROM tbl_booking b " +
                "JOIN tbl_user u ON u.u_id = b.u_id " +
                "JOIN tbl_transportation t ON t.t_id = b.t_id " +
                "LEFT JOIN tbl_user so ON so.u_id = t.staff_owner_id";
        String[] headers = {"BookingID", "Client", "Transportation", "Date", "Status", "Payment", "Staff"};
        String[] cols = {"b_id", "client", "t_name", "booking_date", "status", "payment_status", "staff"};
        config conf = new config();
        conf.viewRecords(query, headers, cols);
    }

    private static void viewTransportations(boolean isAdmin, int userId) {
        String query = isAdmin ?
            "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation WHERE archived = 0 AND t_status = 'Scheduled' AND schedule_date IS NOT NULL AND date(schedule_date) >= date('now') ORDER BY date(schedule_date)" :
            "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation WHERE archived = 0 AND t_status = 'Scheduled' AND schedule_date IS NOT NULL AND date(schedule_date) >= date('now') AND staff_owner_id = ? ORDER BY date(schedule_date)";
        String[] headers = {"ID", "Name", "Desc", "Cap", "Price", "Schedule"};
        String[] cols = {"t_id", "t_name", "t_desc", "capacity", "price", "schedule_date"};
        config conf = new config();
        if (isAdmin) {
            conf.viewRecords(query, headers, cols);
        } else {
            conf.viewRecords(query, headers, cols, userId);
        }
    }

    private static void viewBookingsArchiveStaff(int staffId) {
        String query = "SELECT b.b_id, u.u_name AS client, t.t_name, b.booking_date, b.status, b.payment_status " +
                "FROM tbl_booking b " +
                "JOIN tbl_user u ON u.u_id = b.u_id " +
                "JOIN tbl_transportation t ON t.t_id = b.t_id " +
                "WHERE t.staff_owner_id = ?";
        String[] headers = {"BookingID", "Client", "Transportation", "Date", "Status", "Payment"};
        config conf = new config();
        java.util.List<java.util.Map<String, Object>> rows = conf.fetchRecords(query, staffId);
        config out = new config();
        out.println("------------------------------------------------------------------------------------------------");
        out.printf("| %-10s | %-20s | %-20s | %-12s | %-10s | %-12s |\n", headers[0], headers[1], headers[2], headers[3], headers[4], headers[5]);
        out.println("------------------------------------------------------------------------------------------------");
        for (java.util.Map<String, Object> r : rows) {
            out.printf("| %-10s | %-20s | %-20s | %-12s | %-10s | %-12s |\n",
                    r.get("b_id"), r.get("client"), r.get("t_name"), r.get("booking_date"), r.get("status"), r.get("payment_status"));
        }
        out.println("------------------------------------------------------------------------------------------------");
    }

    private static void listTransportationsForClient() {
        String query = "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation " +
                "WHERE archived = 0 AND t_status = 'Scheduled' AND schedule_date IS NOT NULL AND date(schedule_date) >= date('now')";
        String[] headers = {"ID", "Name", "Desc", "Cap", "Price", "Schedule"};
        String[] cols = {"t_id", "t_name", "t_desc", "capacity", "price", "schedule_date"};
        config conf = new config();
        conf.viewRecords(query, headers, cols);
    }

    private static void clientBookRide(int clientId, Scanner sc) {
        config out = new config();
        String countSql = "SELECT COUNT(*) AS cnt FROM tbl_transportation WHERE archived = 0 AND t_status = 'Scheduled' AND schedule_date IS NOT NULL AND date(schedule_date) >= date('now')";
        java.util.List<java.util.Map<String, Object>> cntRows = new config().fetchRecords(countSql);
        int cnt = 0;
        if (!cntRows.isEmpty() && cntRows.get(0).get("cnt") != null) {
            cnt = Integer.parseInt(cntRows.get(0).get("cnt").toString());
        }
        if (cnt == 0) {
            out.println("No transportation available to book at the moment. Please try again later.");
            return;
        }

        listTransportationsForClient();
        out.print("Enter transportation ID to book: ");
        int tId = sc.nextInt();
        String existsSql = "SELECT t_id, capacity, t_name, price FROM tbl_transportation WHERE t_id = ? AND archived = 0 AND t_status = 'Scheduled' AND schedule_date IS NOT NULL AND date(schedule_date) >= date('now')";
        java.util.List<java.util.Map<String, Object>> exists = new config().fetchRecords(existsSql, tId);
        if (exists.isEmpty()) {
            out.println("Invalid transportation ID. Booking cancelled.");
            return;
        }
        
        int capacity = Integer.parseInt(exists.get(0).get("capacity").toString());
        String bookedCountSql = "SELECT COUNT(*) AS booked FROM tbl_booking WHERE t_id = ? AND status != 'Cancelled'";
        java.util.List<java.util.Map<String, Object>> bookedRows = new config().fetchRecords(bookedCountSql, tId);
        int bookedCount = 0;
        if (!bookedRows.isEmpty() && bookedRows.get(0).get("booked") != null) {
            bookedCount = Integer.parseInt(bookedRows.get(0).get("booked").toString());
        }
        
        if (bookedCount >= capacity) {
            out.println("Sorry, this transportation is fully booked. No available seats.");
            return;
        }
        
        String date = java.time.LocalDate.now().toString();
        out.println("Booking date automatically set to: " + date);
        String sql = "INSERT INTO tbl_booking(u_id, t_id, booking_date, status, payment_status) VALUES (?,?,?,?,?)";
        config conf = new config();
        int bookingId = conf.addRecordAndGetId(sql, clientId, tId, date, "Booked", "Pending");
        
        if (bookingId > 0) {
            String tName = exists.get(0).get("t_name") != null ? exists.get(0).get("t_name").toString() : "";
            double tPrice = 0.0;
            if (exists.get(0).get("price") != null) {
                try { tPrice = Double.parseDouble(exists.get(0).get("price").toString()); } catch (Exception ignore) {}
            }
            java.util.List<java.util.Map<String, Object>> userRows = conf.fetchRecords("SELECT u_name FROM tbl_user WHERE u_id = ?", clientId);
            String uName = "";
            if (!userRows.isEmpty() && userRows.get(0).get("u_name") != null) {
                uName = userRows.get(0).get("u_name").toString();
            }

            String receiptSql = "INSERT INTO tbl_receipt(b_id, u_id, u_name, t_id, t_name, price, booking_date) VALUES (?,?,?,?,?,?,?)";
            conf.addRecord(receiptSql, bookingId, clientId, uName, tId, tName, tPrice, date);
            out.println("Receipt generated successfully!");
            out.println("Available seats remaining: " + (capacity - bookedCount - 1));
        }
    }

    private static void viewClientBookings(int clientId) {
        String query = "SELECT b_id, t.t_name, booking_date, status, payment_status FROM tbl_booking b JOIN tbl_transportation t ON t.t_id = b.t_id WHERE u_id = ?";
        java.util.List<java.util.Map<String, Object>> rows = new config().fetchRecords(query, clientId);
        config out = new config();
        out.println("----------------------------------------------------------------------------------------");
        out.printf("| %-10s | %-20s | %-12s | %-10s | %-12s |\n", "BookingID", "Transportation", "Date", "Status", "Payment");
        out.println("----------------------------------------------------------------------------------------");
        for (java.util.Map<String, Object> r : rows) {
            out.printf("| %-10s | %-20s | %-12s | %-10s | %-12s |\n",
                    r.get("b_id"), r.get("t_name"), r.get("booking_date"), r.get("status"), r.get("payment_status"));
        }
        out.println("----------------------------------------------------------------------------------------");
    }

    private static void viewClientReceipts(int clientId) {
        String query = "SELECT r.r_id, t.t_name, t.price, b.booking_date, u.u_name " +
                "FROM tbl_receipt r " +
                "JOIN tbl_booking b ON b.b_id = r.b_id " +
                "JOIN tbl_transportation t ON t.t_id = b.t_id " +
                "JOIN tbl_user u ON u.u_id = b.u_id " +
                "WHERE b.u_id = ? ORDER BY r.r_id DESC";
        java.util.List<java.util.Map<String, Object>> rows = new config().fetchRecords(query, clientId);
        config out = new config();
        if (rows.isEmpty()) {
            out.println("No receipts found.");
            return;
        }
        out.println("----------------------------------------------------------------------------------------");
        out.printf("| %-10s | %-30s | %-15s | %-20s | %-20s |\n", "ReceiptID", "Transportation", "Price", "Booking Date", "Client Name");
        out.println("----------------------------------------------------------------------------------------");
        for (java.util.Map<String, Object> r : rows) {
            out.printf("| %-10s | %-30s | %-15s | %-20s | %-20s |\n",
                    r.get("r_id"), r.get("t_name"), r.get("price"), r.get("booking_date"), r.get("u_name"));
        }
        out.println("----------------------------------------------------------------------------------------");
    }

    private static void viewAllReceipts() {
        String query = "SELECT r.r_id, t.t_name, t.price, b.booking_date, u.u_name " +
            "FROM tbl_receipt r " +
            "JOIN tbl_booking b ON b.b_id = r.b_id " +
            "JOIN tbl_transportation t ON t.t_id = b.t_id " +
            "JOIN tbl_user u ON u.u_id = b.u_id " +
            "ORDER BY r.r_id DESC";
        java.util.List<java.util.Map<String, Object>> rows = new config().fetchRecords(query);
        config out = new config();
        if (rows.isEmpty()) {
            out.println("No receipts found.");
            return;
        }
        out.println("----------------------------------------------------------------------------------------");
        out.printf("| %-10s | %-30s | %-15s | %-20s | %-20s |\n", "ReceiptID", "Transportation", "Price", "Booking Date", "Client Name");
        out.println("----------------------------------------------------------------------------------------");
        for (java.util.Map<String, Object> r : rows) {
            out.printf("| %-10s | %-30s | %-15s | %-20s | %-20s |\n",
                    r.get("r_id"), r.get("t_name"), r.get("price"), r.get("booking_date"), r.get("u_name"));
        }
        out.println("----------------------------------------------------------------------------------------");
    }

    private static void viewReceiptDetails(int userId, boolean isAdmin, Scanner sc) {
        config out = new config();
        // First, show available receipts the caller can access
        String listSql = isAdmin ?
            "SELECT r.r_id, t.t_name, r.price, r.booking_date, u.u_name FROM tbl_receipt r JOIN tbl_booking b ON b.b_id = r.b_id JOIN tbl_transportation t ON t.t_id = r.t_id JOIN tbl_user u ON u.u_id = r.u_id ORDER BY r.r_id DESC" :
            "SELECT r.r_id, t.t_name, r.price, r.booking_date FROM tbl_receipt r JOIN tbl_booking b ON b.b_id = r.b_id JOIN tbl_transportation t ON t.t_id = r.t_id WHERE r.u_id = ? ORDER BY r.r_id DESC";

        java.util.List<java.util.Map<String, Object>> available = isAdmin ? new config().fetchRecords(listSql) : new config().fetchRecords(listSql, userId);
        if (available.isEmpty()) {
            out.println("No receipts available to view.");
            return;
        }
        out.println("----------------------------------------------------------------------------------------");
        if (isAdmin) {
            out.printf("| %-10s | %-30s | %-15s | %-20s | %-20s |\n", "ReceiptID", "Transportation", "Price", "Booking Date", "Client Name");
        } else {
            out.printf("| %-10s | %-30s | %-15s | %-20s |\n", "ReceiptID", "Transportation", "Price", "Booking Date");
        }
        out.println("----------------------------------------------------------------------------------------");
        for (java.util.Map<String, Object> a : available) {
            if (isAdmin) {
                out.printf("| %-10s | %-30s | %-15s | %-20s | %-20s |\n", a.get("r_id"), a.get("t_name"), a.get("price"), a.get("booking_date"), a.get("u_name"));
            } else {
                out.printf("| %-10s | %-30s | %-15s | %-20s |\n", a.get("r_id"), a.get("t_name"), a.get("price"), a.get("booking_date"));
            }
        }
        out.println("----------------------------------------------------------------------------------------");

        out.print("Enter Receipt ID to view: ");
        int rid = sc.nextInt();

        String query = "SELECT r.r_id, r.b_id, r.u_id, r.u_name, r.t_id, r.t_name, r.price, r.booking_date, b.u_id AS booking_user " +
            "FROM tbl_receipt r " +
            "JOIN tbl_booking b ON b.b_id = r.b_id " +
            "WHERE r.r_id = ?";
        java.util.List<java.util.Map<String, Object>> rows = new config().fetchRecords(query, rid);
        if (rows.isEmpty()) {
            out.println("Receipt not found.");
            return;
        }
        java.util.Map<String, Object> r = rows.get(0);
        int bookingUser = r.get("booking_user") != null ? Integer.parseInt(r.get("booking_user").toString()) : -1;
        if (!isAdmin && bookingUser != userId) {
            out.println("You do not have permission to view this receipt.");
            return;
        }

        out.println("================ Receipt Details ================");
        out.println("Receipt ID : " + r.get("r_id"));
        out.println("Booking ID : " + r.get("b_id"));
        out.println("Client ID  : " + r.get("u_id"));
        out.println("Client Name: " + r.get("u_name"));
        out.println("Transport ID: " + r.get("t_id"));
        out.println("Transport Name: " + r.get("t_name"));
        out.println("Price      : " + r.get("price"));
        out.println("Booking Date: " + r.get("booking_date"));
        out.println("=================================================");
    }

    private static void managePayments(Scanner sc) {
        config out = new config();
        config conf = new config();
        String query = "SELECT b.b_id, u.u_name AS client, t.t_name, b.booking_date, b.payment_status " +
                "FROM tbl_booking b " +
                "JOIN tbl_user u ON u.u_id = b.u_id " +
                "JOIN tbl_transportation t ON t.t_id = b.t_id " +
                "ORDER BY b.booking_date DESC";
        java.util.List<java.util.Map<String, Object>> rows = conf.fetchRecords(query);
        if (rows.isEmpty()) {
            out.println("No bookings found.");
            return;
        }
        out.println("----------------------------------------------------------------------------------------");
        out.printf("| %-10s | %-20s | %-30s | %-15s |\n", "BookingID", "Client", "Transportation", "Payment");
        out.println("----------------------------------------------------------------------------------------");
        for (java.util.Map<String, Object> r : rows) {
            out.printf("| %-10s | %-20s | %-30s | %-15s |\n",
                    r.get("b_id"), r.get("client"), r.get("t_name"), r.get("payment_status"));
        }
        out.println("----------------------------------------------------------------------------------------");

        out.print("Enter Booking ID to update payment status (or 0 to cancel): ");
        int bid = sc.nextInt();
        if (bid == 0) return;

        java.util.List<java.util.Map<String, Object>> chk = conf.fetchRecords("SELECT payment_status FROM tbl_booking WHERE b_id = ?", bid);
        if (chk.isEmpty()) {
            out.println("Invalid Booking ID.");
            return;
        }

        out.println("1. Mark as Paid");
        out.println("2. Mark as Pending");
        out.println("3. Mark as Refunded");
        out.println("4. Cancel");
        out.print("Choose action: ");
        int act = sc.nextInt();
        String newStatus = null;
        switch (act) {
            case 1:
                newStatus = "Paid";
                break;
            case 2:
                newStatus = "Pending";
                break;
            case 3:
                newStatus = "Refunded";
                break;
            default:
                out.println("Action cancelled.");
                return;
        }

        int affected = conf.updateRecord("UPDATE tbl_booking SET payment_status = ? WHERE b_id = ?", newStatus, bid);
        if (affected > 0) {
            out.println("Payment status updated to: " + newStatus);
        } else {
            out.println("Failed to update payment status.");
        }
    }

    private static void cancelBooking(int clientId, Scanner sc) {
        config out = new config();
        viewClientBookings(clientId);
        out.print("Enter Booking ID to cancel: ");
        int bookingId = sc.nextInt();
        
        String checkSql = "SELECT b_id, status FROM tbl_booking WHERE b_id = ? AND u_id = ?";
        java.util.List<java.util.Map<String, Object>> checkRows = new config().fetchRecords(checkSql, bookingId, clientId);
        if (checkRows.isEmpty()) {
            out.println("Invalid Booking ID or you don't have permission to cancel this booking.");
            return;
        }
        
        String currentStatus = checkRows.get(0).get("status").toString();
        if ("Cancelled".equals(currentStatus)) {
            out.println("This booking is already cancelled.");
            return;
        }
        
        if ("Completed".equals(currentStatus)) {
            out.println("Cannot cancel a completed booking.");
            return;
        }
        
        String updateSql = "UPDATE tbl_booking SET status = 'Cancelled', payment_status = 'Refunded' WHERE b_id = ? AND u_id = ?";
        int affected = new config().updateRecord(updateSql, bookingId, clientId);
        if (affected > 0) {
            out.println("Booking cancelled successfully. Payment will be refunded.");
        } else {
            out.println("Failed to cancel booking.");
        }
    }

    private static void changePassword(int userId, Scanner sc) {
        config out = new config();
        out.print("Enter current password: ");
        String cur = sc.next();
        String checkSql = "SELECT * FROM tbl_user WHERE u_id = ? AND u_pass = ?";
        java.util.List<java.util.Map<String, Object>> rows = new config().fetchRecords(checkSql, userId, cur);
        if (rows.isEmpty()) {
            out.println("Current password incorrect.");
            return;
        }
        out.print("Enter new password: ");
        String np = sc.next();
        String upd = "UPDATE tbl_user SET u_pass = ? WHERE u_id = ?";
        new config().updateRecord(upd, np, userId);
        out.println("Password updated.");
    }

    private static void adminDashboard(int userId, Scanner sc) {
        while (true) {
            config out = new config();
            updateExpiredTransportations();
            out.println("=== ADMIN DASHBOARD ===");
            out.println("1. Add Transportation");
            out.println("2. View Users");
            out.println("3. Approve Account");
            out.println("4. View Transportations");
            out.println("5. View Bookings Archive");
            out.println("6. Mark Transportation Completed");
            out.println("7. Remove Transportation");
            out.println("8. Transportation Archive");
            out.println("10. View Receipts");
            out.println("11. View Receipt Details");
            out.println("12. Manage Payments");
            out.println("9. Logout");
            out.print("Enter choice: ");
            int ch = sc.nextInt();
            switch (ch) {
                case 1:
                    addTransportation(userId, sc);
                    break;
                case 2:
                    viewUsers();
                    break;
                case 3:
                    approveUserAccount(sc);
                    break;
                case 4:
                    viewTransportations(true, userId);
                    break;
                case 5:
                    viewBookingsArchiveAdmin();
                    break;
                case 6:
                    markTransportationCompleted(sc, userId, true);
                    break;
                case 7:
                    removeTransportation(sc, userId, true);
                    break;
                case 8:
                    manageArchivedTransportations(sc, userId, true);
                    break;
                case 10:
                    viewAllReceipts();
                    break;
                case 11:
                    viewReceiptDetails(userId, true, sc);
                    break;
                case 12:
                    managePayments(sc);
                    break;
                case 9:
                    return;
                default:
                    out.println("Invalid choice.");
            }
        }
    }

    private static void staffDashboard(int userId, Scanner sc) {
        while (true) {
            config out = new config();
            updateExpiredTransportations();
            out.println("=== STAFF DASHBOARD ===");
            out.println("1. Add Transportation");
            out.println("2. View Users");
            out.println("3. Approve Account");
            out.println("4. View Transportations");
            out.println("5. View My Clients' Bookings");
            out.println("6. Mark Transportation Completed");
            out.println("7. Remove Transportation");
            out.println("8. Transportation Archive (Recycle Bin)");
            out.println("9. Logout");
            out.print("Enter choice: ");
            int ch = sc.nextInt();
            switch (ch) {
                case 1:
                    addTransportation(userId, sc);
                    break;
                case 2:
                    viewUsers();
                    break;
                case 3:
                    approveUserAccount(sc);
                    break;
                case 4:
                    viewTransportations(false, userId);
                    break;
                case 5:
                    viewBookingsArchiveStaff(userId);
                    break;
                case 6:
                    markTransportationCompleted(sc, userId, false);
                    break;
                case 7:
                    removeTransportation(sc, userId, false);
                    break;
                case 8:
                    manageArchivedTransportations(sc, userId, false);
                    break;
                case 9:
                    return;
                default:
                    out.println("Invalid choice.");
            }
        }
    }

    private static void clientDashboard(int userId, Scanner sc) {
        while (true) {
            config out = new config();
            updateExpiredTransportations();
            out.println("=== CLIENT DASHBOARD ===");
            out.println("1. Book a Ride");
            out.println("2. View My Booking History");
            out.println("3. View My Receipts");
            out.println("4. Cancel Booking");
            out.println("5. Change Password");
            out.println("6. Logout");
            out.print("Enter choice: ");
            int ch = sc.nextInt();
            switch (ch) {
                case 1:
                    clientBookRide(userId, sc);
                    break;
                case 2:
                    viewClientBookings(userId);
                    break;
                case 3:
                    viewClientReceipts(userId);
                    out.print("Do you want to view a receipt's details? (Y/N): ");
                    char yn = sc.next().charAt(0);
                    if (yn == 'Y' || yn == 'y') {
                        viewReceiptDetails(userId, false, sc);
                    }
                    break;
                case 4:
                    cancelBooking(userId, sc);
                    break;
                case 5:
                    changePassword(userId, sc);
                    break;
                case 6:
                    return;
                default:
                    out.println("Invalid choice.");
            }
        }
    }

    private static void updateExpiredTransportations() {
        String sql = "UPDATE tbl_transportation SET t_status = 'Expired' WHERE schedule_date IS NOT NULL AND date(schedule_date) < date('now') AND t_status = 'Scheduled'";
        new config().updateRecord(sql);
    }

    private static void markTransportationCompleted(Scanner sc, int userId, boolean isAdmin) {
        config out = new config();
        String query = isAdmin ?
            "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation WHERE archived = 0 AND t_status = 'Scheduled'" :
            "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation WHERE archived = 0 AND t_status = 'Scheduled' AND staff_owner_id = ?";
        String[] headers = {"ID", "Name", "Desc", "Cap", "Price", "Schedule"};
        String[] cols = {"t_id", "t_name", "t_desc", "capacity", "price", "schedule_date"};
        config conf = new config();
        if (isAdmin) {
            conf.viewRecords(query, headers, cols);
        } else {
            conf.viewRecords(query, headers, cols, userId);
        }
        out.print("Enter Transportation ID to mark as Completed: ");
        int tid = sc.nextInt();
        String upd = isAdmin ?
            "UPDATE tbl_transportation SET t_status = 'Completed' WHERE t_id = ? AND archived = 0" :
            "UPDATE tbl_transportation SET t_status = 'Completed' WHERE t_id = ? AND staff_owner_id = ? AND archived = 0";
        int affected = isAdmin ?
            new config().updateRecord(upd, tid) :
            new config().updateRecord(upd, tid, userId);
        if (affected > 0) {
            out.println("Transportation marked as Completed.");
        } else {
            out.println("Invalid ID or not eligible.");
        }
    }

    private static void removeTransportation(Scanner sc, int userId, boolean isAdmin) {
        config out = new config();
        String query = isAdmin ?
            "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation WHERE archived = 0" :
            "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation WHERE archived = 0 AND staff_owner_id = ?";
        String[] headers = {"ID", "Name", "Desc", "Cap", "Price", "Schedule"};
        String[] cols = {"t_id", "t_name", "t_desc", "capacity", "price", "schedule_date"};
        config conf = new config();
        if (isAdmin) {
            conf.viewRecords(query, headers, cols);
        } else {
            conf.viewRecords(query, headers, cols, userId);
        }
        out.print("Enter Transportation ID to remove (archive): ");
        int tid = sc.nextInt();
        String upd = isAdmin ?
            "UPDATE tbl_transportation SET archived = 1 WHERE t_id = ? AND archived = 0" :
            "UPDATE tbl_transportation SET archived = 1 WHERE t_id = ? AND staff_owner_id = ? AND archived = 0";
        int affected = isAdmin ?
            new config().updateRecord(upd, tid) :
            new config().updateRecord(upd, tid, userId);
        if (affected > 0) {
            out.println("Transportation archived (moved to archive).");
        } else {
            out.println("Invalid ID or already archived.");
        }
    }

    private static void manageArchivedTransportations(Scanner sc, int userId, boolean isAdmin) {
        config out = new config();
        String query = isAdmin ?
            "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation WHERE archived = 1" :
            "SELECT t_id, t_name, t_desc, capacity, price, schedule_date FROM tbl_transportation WHERE archived = 1 AND staff_owner_id = ?";
        String[] headers = {"ID", "Name", "Desc", "Cap", "Price", "Schedule"};
        String[] cols = {"t_id", "t_name", "t_desc", "capacity", "price", "schedule_date"};
        config conf = new config();
        if (isAdmin) {
            conf.viewRecords(query, headers, cols);
        } else {
            conf.viewRecords(query, headers, cols, userId);
        }
        out.println("1. Restore Transportation");
        out.println("2. Permanently Delete Transportation");
        out.println("3. Back");
        out.print("Enter choice: ");
        int ch = sc.nextInt();
        switch (ch) {
            case 1:
                out.print("Enter Transportation ID to restore: ");
                int rid = sc.nextInt();
                String checkSql = isAdmin ?
                    "SELECT t_status FROM tbl_transportation WHERE t_id = ? AND archived = 1" :
                    "SELECT t_status FROM tbl_transportation WHERE t_id = ? AND staff_owner_id = ? AND archived = 1";
                java.util.List<java.util.Map<String, Object>> rows = isAdmin ?
                    new config().fetchRecords(checkSql, rid) :
                    new config().fetchRecords(checkSql, rid, userId);
                if (rows.isEmpty()) {
                    out.println("Invalid ID or not archived.");
                    break;
                }
                String status = rows.get(0).get("t_status").toString();
                if ("Expired".equals(status)) {
                    out.println("Cannot restore an expired transportation.");
                    break;
                }
                String restore = isAdmin ?
                    "UPDATE tbl_transportation SET archived = 0 WHERE t_id = ? AND archived = 1" :
                    "UPDATE tbl_transportation SET archived = 0 WHERE t_id = ? AND staff_owner_id = ? AND archived = 1";
                int restored = isAdmin ?
                    new config().updateRecord(restore, rid) :
                    new config().updateRecord(restore, rid, userId);
                if (restored > 0) {
                    out.println("Transportation restored.");
                } else {
                    out.println("Invalid ID or not archived.");
                }
                break;
            case 2:
                out.print("Enter Transportation ID to permanently delete: ");
                int did = sc.nextInt();
                String delReceipts = "DELETE FROM tbl_receipt WHERE b_id IN (SELECT b_id FROM tbl_booking WHERE t_id = ?)";
                String delBookings = isAdmin ?
                    "DELETE FROM tbl_booking WHERE t_id = ?" :
                    "DELETE FROM tbl_booking WHERE t_id = ? AND t_id IN (SELECT t_id FROM tbl_transportation WHERE staff_owner_id = ?)";
                new config().updateRecord(delReceipts, did);
                if (isAdmin) {
                    new config().updateRecord(delBookings, did);
                } else {
                    new config().updateRecord(delBookings, did, userId);
                }
                String del = isAdmin ?
                    "DELETE FROM tbl_transportation WHERE t_id = ? AND archived = 1" :
                    "DELETE FROM tbl_transportation WHERE t_id = ? AND staff_owner_id = ? AND archived = 1";
                int deleted = isAdmin ?
                    new config().updateRecord(del, did) :
                    new config().updateRecord(del, did, userId);
                if (deleted > 0) {
                    out.println("Transportation permanently deleted.");
                } else {
                    out.println("Invalid ID or not archived.");
                }
                break;
            case 3:
            default:
                break;
        }
    }

    public static void main(String[] args) {
        config.connectDB();
        config.initializeSchema();
        updateExpiredTransportations();
        int choice;
        char cont;
        Scanner sc = new Scanner(System.in);
        config con = new config();

        do {
            config out = new config();
            out.println("===== MAIN MENU =====");
            out.println("1. Login");
            out.println("2. Register");
            out.println("3. Exit");
            out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    out.print("Enter email: ");
                    String em = sc.next();
                    out.print("Enter Password: ");
                    String pas = sc.next();
                    
                    while (true) {
                        String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
                        java.util.List<java.util.Map<String, Object>> result = con.fetchRecords(qry, em, pas);
                        if (result.isEmpty()) {
                            out.println("INVALID CREDENTIALS");
                            break;
                        } else {
                            java.util.Map<String, Object> user = result.get(0);
                            String stat = user.get("u_status").toString();
                            String type = user.get("u_type").toString();
                            int userId = Integer.parseInt(user.get("u_id").toString());
                            if (!"Approved".equals(stat)) {
                                out.println("Account is not approved yet. Please contact the Admin or wait for approval.");
                                break;
                            } else {
                                out.println("LOGIN SUCCESS!");
                                if (type.equals("Admin")) {
                                    adminDashboard(userId, sc);
                                } else if (type.equals("Staff")) {
                                    staffDashboard(userId, sc);
                                } else if (type.equals("Client")) {
                                    clientDashboard(userId, sc);
                                } else {
                                    out.println("Unknown role.");
                                }
                                break;
                            }
                        }
                    }
                    break;

                case 2:
                    out.print("Enter user name: ");
                    String name = sc.next();
                    out.print("Enter user email: ");
                    String email = sc.next();

                    // Validate email format and uniqueness
                    while (true) {
                        // basic email format check
                        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                            out.print("Invalid email format. Please enter a valid email: ");
                            email = sc.next();
                            continue;
                        }

                        String qry = "SELECT 1 FROM tbl_user WHERE u_email = ?";
                        java.util.List<java.util.Map<String, Object>> result = con.fetchRecords(qry, email);
                        if (result.isEmpty()) {
                            break; 
                        } else {
                            out.print("Email already used. Please enter another email: ");
                            email = sc.next();
                        }
                    }

                    out.print("Enter user Type (1 - Admin/2 - Staff/3 - Client): ");
                    int type = sc.nextInt();
                    while (type < 1 || type > 3) {
                        out.print("Invalid, choose between 1..3 only: ");
                        type = sc.nextInt();
                    }
                    String tp = "";
                    if (type == 1) {
                        tp = "Admin";
                    } else if (type == 2) {
                        tp = "Staff";
                    } else {
                        tp = "Client";
                    }

                    out.print("Enter Password: ");
                    String pass = sc.next();
                    
                    String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    con.addRecord(sql, name, email, tp, "Pending", pass);
                    break;

                case 3:
                    return;

                default:
                    out.println("Invalid choice.");
            }

            out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        new config().println("Thank you! Program ended.");
    }
}
