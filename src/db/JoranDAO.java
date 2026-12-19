package db;

import model.Joran;
import java.sql.*;
import java.util.ArrayList;

public class JoranDAO {

    public ArrayList<Joran> getAll() throws SQLException {
        ArrayList<Joran> daftar = new ArrayList<>();
        String sql = "SELECT * FROM joran ORDER BY id";
        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                daftar.add(buat(rs));
            }
        }
        return daftar;
    }

    public Joran getById(int id) throws SQLException {
        String sql = "SELECT * FROM joran WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? buat(rs) : null;
            }
        }
    }

    public Joran getDefault() throws SQLException {
        String sql = "SELECT * FROM joran ORDER BY harga, id LIMIT 1";
        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? buat(rs) : null;
        }
    }

    private Joran buat(ResultSet rs) throws SQLException {
        return new Joran(rs.getInt("id"), rs.getString("nama"), rs.getInt("level"),
                         rs.getInt("kekuatan"), rs.getInt("ketahanan"), rs.getInt("hoki"),
                         rs.getInt("harga"));
    }
}
