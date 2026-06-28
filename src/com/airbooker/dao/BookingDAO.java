package com.airbooker.dao;

import com.airbooker.model.Booking;
import com.airbooker.util.DBConnection;

import java.sql.Statement;
import java.sql.*;
import java.util.*;

public class BookingDAO {

    private SeatDAO seatDAO = new SeatDAO();

    /**
     * Book a ticket with specific seat numbers.
     * Uses a transaction to lock seats and insert booking atomically.
     */
    public boolean bookTicket(int userId, int flightId, String seatClass, String[] seatNums,
                              String passengerName, String passengerAge, String paymentMethod) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int seats = seatNums.length;

            // Lock flight row
            PreparedStatement lock = con.prepareStatement(
                "SELECT economy_seats,business_seats,economy_price,business_price FROM flights WHERE flight_id=? FOR UPDATE"
            );
            lock.setInt(1, flightId);
            ResultSet rs = lock.executeQuery();
            if (!rs.next()) { con.rollback(); return false; }

            int available = seatClass.equalsIgnoreCase("Economy")
                    ? rs.getInt("economy_seats") : rs.getInt("business_seats");
            double unitPrice = seatClass.equalsIgnoreCase("Economy")
                    ? rs.getDouble("economy_price") : rs.getDouble("business_price");

            if (available < seats) { con.rollback(); return false; }

            // Mark seats booked in seats table (only if seats table has data)
            try {
                PreparedStatement checkSeats = con.prepareStatement(
                    "SELECT COUNT(*) FROM seats WHERE flight_id=?"
                );
                checkSeats.setInt(1, flightId);
                ResultSet sr = checkSeats.executeQuery();
                if (sr.next() && sr.getInt(1) > 0) {
                    boolean seatsOk = seatDAO.markSeatsBooked(con, flightId, seatNums);
                    if (!seatsOk) { con.rollback(); return false; }
                }
                // If seats table is empty, skip seat-level locking (still works)
            } catch (Exception ignored) {}

            double total = unitPrice * seats;
            String seatNumStr = String.join(",", seatNums);

            // Insert booking
            PreparedStatement ins = con.prepareStatement(
                "INSERT INTO bookings(user_id,flight_id,seat_class,seats_booked,seat_numbers,total_price,passenger_name,passenger_age,payment_method) VALUES(?,?,?,?,?,?,?,?,?)"
            );
            ins.setInt(1, userId);
            ins.setInt(2, flightId);
            ins.setString(3, seatClass);
            ins.setInt(4, seats);
            ins.setString(5, seatNumStr);
            ins.setDouble(6, total);
            ins.setString(7, passengerName);
            ins.setString(8, passengerAge);
            ins.setString(9, paymentMethod);
            ins.executeUpdate();

            // Update available seat count
            String upd = seatClass.equalsIgnoreCase("Economy")
                    ? "UPDATE flights SET economy_seats=economy_seats-? WHERE flight_id=?"
                    : "UPDATE flights SET business_seats=business_seats-? WHERE flight_id=?";
            PreparedStatement updPS = con.prepareStatement(upd);
            updPS.setInt(1, seats);
            updPS.setInt(2, flightId);
            updPS.executeUpdate();

            con.commit();
            return true;
        } catch (Exception e) {
            try { if (con != null) con.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            return false;
        } finally {
            try { if (con != null) con.close(); } catch (Exception ex) {}
        }
    }

    /**
     * Same as bookTicket but returns the new booking_id (or -1 on failure).
     */
    public int bookTicketReturnId(int userId, int flightId, String seatClass,
                                  String[] seatNums, String passengerName,
                                  String passengerAge, String paymentMethod) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            int seats = seatNums.length;

            PreparedStatement lock = con.prepareStatement(
                "SELECT economy_seats,business_seats,economy_price,business_price FROM flights WHERE flight_id=? FOR UPDATE");
            lock.setInt(1, flightId);
            ResultSet rs = lock.executeQuery();
            if (!rs.next()) { con.rollback(); return -1; }

            int available = seatClass.equalsIgnoreCase("Economy")
                ? rs.getInt("economy_seats") : rs.getInt("business_seats");
            double unitPrice = seatClass.equalsIgnoreCase("Economy")
                ? rs.getDouble("economy_price") : rs.getDouble("business_price");
            if (available < seats) { con.rollback(); return -1; }

            try {
                PreparedStatement cs = con.prepareStatement("SELECT COUNT(*) FROM seats WHERE flight_id=?");
                cs.setInt(1, flightId);
                ResultSet sr = cs.executeQuery();
                if (sr.next() && sr.getInt(1) > 0) {
                    if (!seatDAO.markSeatsBooked(con, flightId, seatNums)) { con.rollback(); return -1; }
                }
            } catch (Exception ignored) {}

            double total = unitPrice * seats;
            PreparedStatement ins = con.prepareStatement(
                "INSERT INTO bookings(user_id,flight_id,seat_class,seats_booked,seat_numbers,"
              + "total_price,passenger_name,passenger_age,payment_method) VALUES(?,?,?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ins.setInt(1, userId); ins.setInt(2, flightId);
            ins.setString(3, seatClass); ins.setInt(4, seats);
            ins.setString(5, String.join(",", seatNums));
            ins.setDouble(6, total);
            ins.setString(7, passengerName); ins.setString(8, passengerAge);
            ins.setString(9, paymentMethod);
            ins.executeUpdate();

            int newId = -1;
            ResultSet keys = ins.getGeneratedKeys();
            if (keys.next()) newId = keys.getInt(1);

            String upd = seatClass.equalsIgnoreCase("Economy")
                ? "UPDATE flights SET economy_seats=economy_seats-? WHERE flight_id=?"
                : "UPDATE flights SET business_seats=business_seats-? WHERE flight_id=?";
            PreparedStatement updPS = con.prepareStatement(upd);
            updPS.setInt(1, seats); updPS.setInt(2, flightId);
            updPS.executeUpdate();

            con.commit();
            return newId;
        } catch (Exception e) {
            try { if (con != null) con.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            return -1;
        } finally {
            try { if (con != null) con.close(); } catch (Exception ex) {}
        }
    }

    public List<Booking> getUserBookings(int userId) {
        List<Booking> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT b.*,f.flight_name,f.airline,f.source,f.destination,f.departure_time " +
                "FROM bookings b JOIN flights f ON b.flight_id=f.flight_id " +
                "WHERE b.user_id=? ORDER BY b.booking_time DESC"
            );
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT b.*,f.flight_name,f.airline,f.source,f.destination,f.departure_time " +
                         "FROM bookings b JOIN flights f ON b.flight_id=f.flight_id ORDER BY b.booking_time DESC";
            ResultSet rs = con.createStatement().executeQuery(sql);
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public Booking getBookingById(int bookingId) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT b.*,f.flight_name,f.airline,f.source,f.destination,f.departure_time " +
                "FROM bookings b JOIN flights f ON b.flight_id=f.flight_id WHERE b.booking_id=?"
            );
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean cancelBooking(int bookingId, int userId) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM bookings WHERE booking_id=? AND user_id=? AND status='CONFIRMED'"
            );
            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int flightId = rs.getInt("flight_id");
                String seatClass = rs.getString("seat_class");
                int seatsBooked = rs.getInt("seats_booked");
                String seatNumbers = rs.getString("seat_numbers");

                // Cancel booking
                PreparedStatement upd = con.prepareStatement(
                    "UPDATE bookings SET status='CANCELLED' WHERE booking_id=?"
                );
                upd.setInt(1, bookingId);
                upd.executeUpdate();

                // Restore seat count
                String restoreQ = seatClass.equalsIgnoreCase("Economy")
                        ? "UPDATE flights SET economy_seats=economy_seats+? WHERE flight_id=?"
                        : "UPDATE flights SET business_seats=business_seats+? WHERE flight_id=?";
                PreparedStatement restore = con.prepareStatement(restoreQ);
                restore.setInt(1, seatsBooked);
                restore.setInt(2, flightId);
                restore.executeUpdate();

                con.commit();

                // Release specific seats
                seatDAO.releaseSeats(flightId, seatNumbers);
                return true;
            }
            con.rollback();
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public double getTodayRevenue() {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT COALESCE(SUM(total_price),0) as t FROM bookings WHERE DATE(booking_time)=CURDATE() AND status='CONFIRMED'"
            );
            if (rs.next()) return rs.getDouble("t");
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public int getTotalBookingsToday() {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT COUNT(*) as c FROM bookings WHERE DATE(booking_time)=CURDATE() AND status='CONFIRMED'"
            );
            if (rs.next()) return rs.getInt("c");
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    public double getTotalRevenue() {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT COALESCE(SUM(total_price),0) as t FROM bookings WHERE status='CONFIRMED'"
            );
            if (rs.next()) return rs.getDouble("t");
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    private Booking map(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setFlightId(rs.getInt("flight_id"));
        b.setFlightName(rs.getString("flight_name"));
        try { b.setAirline(rs.getString("airline")); } catch(Exception ignored){}
        b.setSource(rs.getString("source"));
        b.setDestination(rs.getString("destination"));
        b.setDepartureTime(rs.getString("departure_time"));
        b.setSeatClass(rs.getString("seat_class"));
        b.setSeatsBooked(rs.getInt("seats_booked"));
        try { b.setSeatNumbers(rs.getString("seat_numbers")); } catch(Exception ignored){}
        b.setTotalPrice(rs.getDouble("total_price"));
        try { b.setPassengerName(rs.getString("passenger_name")); } catch(Exception ignored){}
        try { b.setPassengerAge(rs.getString("passenger_age")); } catch(Exception ignored){}
        try { b.setPaymentMethod(rs.getString("payment_method")); } catch(Exception ignored){}
        b.setStatus(rs.getString("status"));
        b.setBookingTime(rs.getString("booking_time"));
        return b;
    }
}
