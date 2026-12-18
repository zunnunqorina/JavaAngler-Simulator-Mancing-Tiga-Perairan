package db;

import model.Joran;
import model.Pemain;
import model.Umpan;
import java.sql.*;
import java.util.ArrayList;

public class PemainDAO {

    public Pemain ambilTerakhir() throws SQLException {
        int id, uang, idJoran, idUmpan;
        String nama;
        String sql = "SELECT * FROM pemain ORDER BY id DESC LIMIT 1";
        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (!rs.next()) {
                return null;
            }
            id = rs.getInt("id");
            nama = rs.getString("nama");
            uang = rs.getInt("uang");
            idJoran = rs.getInt("id_joran");
            idUmpan = rs.getInt("id_umpan");
        }
        Joran joran = new JoranDAO().getById(idJoran);
        Umpan umpan = new UmpanDAO().getById(idUmpan);
        return new Pemain(id, nama, uang, joran, umpan);
    }

    public int simpan(Pemain pemain) throws SQLException {
        String sql = "INSERT INTO pemain(nama, uang, id_joran, id_umpan) VALUES (?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pemain.getNama());
            ps.setInt(2, pemain.getUang());
            ps.setInt(3, pemain.getJoran().getId());
            ps.setInt(4, pemain.getUmpan().getId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pemain.setId(keys.getInt(1));
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Pemain gagal disimpan");
    }

    // New Game: hapus semua progres dalam satu transaksi
    public void hapusSemua() throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try (Statement s = c.createStatement()) {
                s.executeUpdate("DELETE FROM akuarium");
                s.executeUpdate("DELETE FROM sesi_mancing");
                s.executeUpdate("DELETE FROM pemain");
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
