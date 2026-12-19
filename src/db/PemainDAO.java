package db;

import model.Joran;
import model.Pemain;
import model.Umpan;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;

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
        Pemain pemain = new Pemain(id, nama, uang, joran, umpan);
        pemain.setJoranTerbuka(ambilIdTerbuka("SELECT id_joran FROM pemain_joran WHERE id_pemain = ?", id));
        pemain.setUmpanTerbuka(ambilIdTerbuka("SELECT id_umpan FROM pemain_umpan WHERE id_pemain = ?", id));
        return pemain;
    }

    private Set<Integer> ambilIdTerbuka(String sql, int idPemain) throws SQLException {
        Set<Integer> hasil = new HashSet<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPemain);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(rs.getInt(1));
                }
            }
        }
        return hasil;
    }

    public int simpan(Pemain pemain) throws SQLException {
        String sqlPemain = "INSERT INTO pemain(nama, uang, id_joran, id_umpan) VALUES (?, ?, ?, ?)";
        String sqlJoran = "INSERT IGNORE INTO pemain_joran(id_pemain, id_joran) VALUES (?, ?)";
        String sqlUmpan = "INSERT IGNORE INTO pemain_umpan(id_pemain, id_umpan) VALUES (?, ?)";
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sqlPemain, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, pemain.getNama());
                ps.setInt(2, pemain.getUang());
                ps.setInt(3, pemain.getJoran().getId());
                ps.setInt(4, pemain.getUmpan().getId());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Pemain gagal disimpan");
                    }
                    pemain.setId(keys.getInt(1));
                }
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
            try (PreparedStatement psJ = c.prepareStatement(sqlJoran);
                 PreparedStatement psU = c.prepareStatement(sqlUmpan)) {
                psJ.setInt(1, pemain.getId());
                psJ.setInt(2, pemain.getJoran().getId());
                psJ.executeUpdate();
                psU.setInt(1, pemain.getId());
                psU.setInt(2, pemain.getUmpan().getId());
                psU.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
        return pemain.getId();
    }

    public void pilihJoran(Pemain pemain, Joran joran) throws SQLException {
        String sql = "UPDATE pemain SET id_joran = ? WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, joran.getId());
            ps.setInt(2, pemain.getId());
            ps.executeUpdate();
        }
        pemain.pilihJoran(joran);
    }

    public void pilihUmpan(Pemain pemain, Umpan umpan) throws SQLException {
        String sql = "UPDATE pemain SET id_umpan = ? WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, umpan.getId());
            ps.setInt(2, pemain.getId());
            ps.executeUpdate();
        }
        pemain.pilihUmpan(umpan);
    }

    public void beliDanPilihJoran(Pemain pemain, Joran joran) throws SQLException {
        int harga = joran.getHarga();
        String sqlBayar = "UPDATE pemain SET uang = uang - ?, id_joran = ? WHERE id = ? AND uang >= ?";
        String sqlUnlock = "INSERT IGNORE INTO pemain_joran(id_pemain, id_joran) VALUES (?, ?)";
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sqlBayar)) {
                ps.setInt(1, harga);
                ps.setInt(2, joran.getId());
                ps.setInt(3, pemain.getId());
                ps.setInt(4, harga);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Uang tidak cukup untuk membuka " + joran.getNama());
                }
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
            try (PreparedStatement ps = c.prepareStatement(sqlUnlock)) {
                ps.setInt(1, pemain.getId());
                ps.setInt(2, joran.getId());
                ps.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
        pemain.kurangiUang(harga);
        pemain.pilihJoran(joran);
    }

    public void beliDanPilihUmpan(Pemain pemain, Umpan umpan) throws SQLException {
        int harga = umpan.getHarga();
        String sqlBayar = "UPDATE pemain SET uang = uang - ?, id_umpan = ? WHERE id = ? AND uang >= ?";
        String sqlUnlock = "INSERT IGNORE INTO pemain_umpan(id_pemain, id_umpan) VALUES (?, ?)";
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sqlBayar)) {
                ps.setInt(1, harga);
                ps.setInt(2, umpan.getId());
                ps.setInt(3, pemain.getId());
                ps.setInt(4, harga);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Uang tidak cukup untuk membuka " + umpan.getNama());
                }
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
            try (PreparedStatement ps = c.prepareStatement(sqlUnlock)) {
                ps.setInt(1, pemain.getId());
                ps.setInt(2, umpan.getId());
                ps.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
        pemain.kurangiUang(harga);
        pemain.pilihUmpan(umpan);
    }

    // New Game: hapus semua progres dalam satu transaksi
    public void hapusSemua() throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try (Statement s = c.createStatement()) {
                s.executeUpdate("DELETE FROM akuarium");
                s.executeUpdate("DELETE FROM sesi_mancing");
                s.executeUpdate("DELETE FROM pemain_joran");
                s.executeUpdate("DELETE FROM pemain_umpan");
                s.executeUpdate("DELETE FROM pemain");
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
