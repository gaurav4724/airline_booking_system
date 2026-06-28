package com.airbooker.dao;

import com.airbooker.model.Seat;
import com.airbooker.util.DBConnection;

import java.sql.*;
import java.util.*;

public class SeatDAO {

    public List<Seat> getSeatsByFlight(int flightId, String seatClass) {
        List<Seat> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM seats WHERE flight_id=? AND seat_class=? ORDER BY seat_number"
            );
            ps.setInt(1, flightId);
            ps.setString(2, seatClass);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Seat s = new Seat();
                s.setSeatId(rs.getInt("seat_id"));
                s.setFlightId(rs.getInt("flight_id"));
                s.setSeatNumber(rs.getString("seat_number"));
                s.setSeatClass(rs.getString("seat_class"));
                s.setBooked(rs.getInt("is_booked") == 1);
                list.add(s);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Mark selected seats as booked.
     * @param flightId  the flight
     * @param seatNums  comma-separated seat numbers e.g. "6A,6B,7C"
     * @return true if all seats successfully marked
     */
    public boolean markSeatsBooked(Connection con, int flightId, String[] seatNums) throws Exception {
        for (String sn : seatNums) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE seats SET is_booked=1 WHERE flight_id=? AND seat_number=? AND is_booked=0"
            );
            ps.setInt(1, flightId);
            ps.setString(2, sn.trim());
            int rows = ps.executeUpdate();
            if (rows == 0) return false; // seat already taken
        }
        return true;
    }

    /**
     * Release seats back to available (on cancellation)
     */
    public void releaseSeats(int flightId, String seatNumbers) {
        if (seatNumbers == null || seatNumbers.isEmpty()) return;
        try (Connection con = DBConnection.getConnection()) {
            for (String sn : seatNumbers.split(",")) {
                PreparedStatement ps = con.prepareStatement(
                    "UPDATE seats SET is_booked=0 WHERE flight_id=? AND seat_number=?"
                );
                ps.setInt(1, flightId);
                ps.setString(2, sn.trim());
                ps.executeUpdate();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public int getAvailableCount(int flightId, String seatClass) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM seats WHERE flight_id=? AND seat_class=? AND is_booked=0"
            );
            ps.setInt(1, flightId);
            ps.setString(2, seatClass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }
}
