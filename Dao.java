package com.traffic;

import java.sql.*;
import java.util.*;
import javafx.application.Platform;
import javafx.scene.control.Alert;

/** All database (JDBC) operations live here. */
public class Dao {

    static void err(Exception e) {
        e.printStackTrace();
        Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, "Database error: " + e.getMessage()).show());
    }

    /** Generic INSERT/UPDATE/DELETE helper. */
    static boolean exec(String sql, Object... args) {
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { err(e); return false; }
    }

    static double scalar(String sql) {
        try (Connection c = DB.get(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) { err(e); return 0; }
    }

    // ---------- LOGIN ----------
    public static String login(String user, String pass) {
        String sql = "SELECT role FROM users WHERE username=? AND password=SHA2(?,256)";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user); ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString(1) : null;
        } catch (SQLException e) { err(e); return null; }
    }

    // ---------- VEHICLES ----------
    public static List<Models.Vehicle> vehicles(String q) {
        List<Models.Vehicle> l = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE plate_no LIKE ? OR owner_name LIKE ? ORDER BY id DESC";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + q + "%"); ps.setString(2, "%" + q + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                l.add(new Models.Vehicle(rs.getInt("id"), rs.getString("plate_no"), rs.getString("owner_name"),
                        rs.getString("vehicle_type"), rs.getString("phone")));
        } catch (SQLException e) { err(e); }
        return l;
    }
    public static boolean addVehicle(String plate, String owner, String type, String phone) {
        return exec("INSERT INTO vehicles(plate_no,owner_name,vehicle_type,phone) VALUES(?,?,?,?)", plate, owner, type, phone);
    }
    public static boolean updateVehicle(int id, String plate, String owner, String type, String phone) {
        return exec("UPDATE vehicles SET plate_no=?,owner_name=?,vehicle_type=?,phone=? WHERE id=?", plate, owner, type, phone, id);
    }
    public static boolean deleteVehicle(int id) { return exec("DELETE FROM vehicles WHERE id=?", id); }

    // ---------- VIOLATIONS ----------
    public static List<Models.Violation> violations(String status) {
        List<Models.Violation> l = new ArrayList<>();
        String sql = "SELECT v.id, ve.plate_no, v.violation_type, v.location, v.fine_amount, v.status, v.violation_date "
                   + "FROM violations v JOIN vehicles ve ON ve.id=v.vehicle_id "
                   + "WHERE (?='ALL' OR v.status=?) ORDER BY v.id DESC";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status); ps.setString(2, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                l.add(new Models.Violation(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getDouble(5), rs.getString(6), rs.getString(7)));
        } catch (SQLException e) { err(e); }
        return l;
    }
    /** Returns number of rows inserted (0 = plate not registered). */
    public static int addViolation(String plate, String type, String location, double fine) {
        String sql = "INSERT INTO violations(vehicle_id,violation_type,location,fine_amount) "
                   + "SELECT id,?,?,? FROM vehicles WHERE plate_no=?";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, type); ps.setString(2, location); ps.setDouble(3, fine); ps.setString(4, plate);
            return ps.executeUpdate();
        } catch (SQLException e) { err(e); return 0; }
    }
    public static boolean markPaid(int id) { return exec("UPDATE violations SET status='PAID' WHERE id=?", id); }

    // ---------- JUNCTIONS & SIGNALS ----------
    public static List<Models.Junction> junctions() {
        List<Models.Junction> l = new ArrayList<>();
        try (Connection c = DB.get(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT * FROM junctions")) {
            while (rs.next())
                l.add(new Models.Junction(rs.getInt("id"), rs.getString("name"),
                        rs.getInt("green_sec"), rs.getInt("yellow_sec"), rs.getInt("red_sec")));
        } catch (SQLException e) { err(e); }
        return l;
    }
    public static boolean updateJunction(Models.Junction j) {
        return exec("UPDATE junctions SET green_sec=?,yellow_sec=?,red_sec=? WHERE id=?",
                j.getGreenSec(), j.getYellowSec(), j.getRedSec(), j.getId());
    }

    // ---------- TRAFFIC DENSITY ----------
    public static boolean addLog(int junctionId, int count) {
        return exec("INSERT INTO traffic_log(junction_id,vehicle_count) VALUES(?,?)", junctionId, count);
    }
    public static List<Integer> log(int junctionId) {
        List<Integer> l = new ArrayList<>();
        String sql = "SELECT vehicle_count FROM traffic_log WHERE junction_id=? ORDER BY id DESC LIMIT 15";
        try (Connection c = DB.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, junctionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) l.add(rs.getInt(1));
        } catch (SQLException e) { err(e); }
        Collections.reverse(l);
        return l;
    }

    // ---------- DASHBOARD ----------
    public static Map<String, Double> violationsByType() {
        Map<String, Double> m = new LinkedHashMap<>();
        try (Connection c = DB.get(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT violation_type, COUNT(*) FROM violations GROUP BY violation_type")) {
            while (rs.next()) m.put(rs.getString(1), rs.getDouble(2));
        } catch (SQLException e) { err(e); }
        return m;
    }
    public static Map<String, Double> trafficByJunction() {
        Map<String, Double> m = new LinkedHashMap<>();
        String sql = "SELECT j.name, COALESCE(SUM(t.vehicle_count),0) FROM junctions j "
                   + "LEFT JOIN traffic_log t ON t.junction_id=j.id GROUP BY j.id, j.name";
        try (Connection c = DB.get(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) m.put(rs.getString(1), rs.getDouble(2));
        } catch (SQLException e) { err(e); }
        return m;
    }
    public static double totalVehicles()   { return scalar("SELECT COUNT(*) FROM vehicles"); }
    public static double totalViolations() { return scalar("SELECT COUNT(*) FROM violations"); }
    public static double pendingFines()    { return scalar("SELECT COALESCE(SUM(fine_amount),0) FROM violations WHERE status='PENDING'"); }
    public static double totalJunctions()  { return scalar("SELECT COUNT(*) FROM junctions"); }
}
