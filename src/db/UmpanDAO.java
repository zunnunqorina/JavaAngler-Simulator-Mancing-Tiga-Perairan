package db;

import model.Umpan;
import java.sql.*;
import java.util.ArrayList;

public class UmpanDAO {

    public ArrayList<Umpan> getAll() throws SQLException {
        ArrayList<Umpan> daftar = new ArrayList<>();
        String sql = "SELECT * FROM umpan ORDER BY id";
        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                daftar.add(buat(rs));
            }
        }
        return daftar;
    }

    public Umpan getById(int id) throws SQLException {
        String sql = "SELECT * FROM umpan WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? buat(rs) : null;
            }
        }
    }

    public Umpan getDefault() throws SQLException {
        String sql = "SELECT * FROM umpan ORDER BY harga, id LIMIT 1";
        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? buat(rs) : null;
        }
    }

    private Umpan buat(ResultSet rs) throws SQLException {
        return new Umpan(rs.getInt("id"), rs.getString("nama"),
                         rs.getDouble("kecepatan_gigit"), rs.getInt("bonus_bintang"),
                         rs.getInt("harga"));
    }
}
