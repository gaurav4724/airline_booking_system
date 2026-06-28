package com.airbooker.dao;

import com.airbooker.model.Flight;
import com.airbooker.util.DBConnection;

import java.sql.*;
import java.util.*;

public class FlightDAO {

    public List<Flight> searchFlights(String source, String destination, String date) {
        List<Flight> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            StringBuilder sql = new StringBuilder(
                "SELECT * FROM flights WHERE LOWER(source) LIKE ? AND LOWER(destination) LIKE ?"
            );
            if (date != null && !date.isEmpty()) sql.append(" AND DATE(departure_time)=?");
            sql.append(" ORDER BY departure_time");
            PreparedStatement ps = con.prepareStatement(sql.toString());
            ps.setString(1, "%" + source.toLowerCase() + "%");
            ps.setString(2, "%" + destination.toLowerCase() + "%");
            if (date != null && !date.isEmpty()) ps.setString(3, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Flight> getAllFlights() {
        List<Flight> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM flights ORDER BY departure_time");
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public Flight getFlightById(int id) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM flights WHERE flight_id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean addFlight(Flight f) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO flights(flight_name,airline,source,destination,departure_time,arrival_time,economy_price,business_price,economy_seats,business_seats) VALUES(?,?,?,?,?,?,?,?,?,?)"
            );
            ps.setString(1, f.getFlightName());
            ps.setString(2, f.getAirline());
            ps.setString(3, f.getSource());
            ps.setString(4, f.getDestination());
            ps.setString(5, f.getDepartureTime());
            ps.setString(6, f.getArrivalTime());
            ps.setDouble(7, f.getEconomyPrice());
            ps.setDouble(8, f.getBusinessPrice());
            ps.setInt(9, f.getEconomySeats());
            ps.setInt(10, f.getBusinessSeats());
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean deleteFlight(int id) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM flights WHERE flight_id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    private Flight map(ResultSet rs) throws SQLException {
        Flight f = new Flight();
        f.setFlightId(rs.getInt("flight_id"));
        f.setFlightName(rs.getString("flight_name"));
        try { f.setAirline(rs.getString("airline")); } catch (Exception ignored) {}
        f.setSource(rs.getString("source"));
        f.setDestination(rs.getString("destination"));
        f.setDepartureTime(rs.getString("departure_time"));
        try { f.setArrivalTime(rs.getString("arrival_time")); } catch (Exception ignored) {}
        f.setEconomyPrice(rs.getDouble("economy_price"));
        f.setBusinessPrice(rs.getDouble("business_price"));
        f.setEconomySeats(rs.getInt("economy_seats"));
        f.setBusinessSeats(rs.getInt("business_seats"));
        return f;
    }
}
