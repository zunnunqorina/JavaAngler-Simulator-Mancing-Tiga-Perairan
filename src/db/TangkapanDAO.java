package db;

import model.Ikan;
import model.JenisIkan;
import model.Lokasi;
import model.Pemain;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TangkapanDAO {
    public static final String KERANJANG = "KERANJANG";
    public static final String KOLEKSI = "KOLEKSI";
    public static final String TERJUAL = "TERJUAL";

    public int simpan(Ikan ikan, Pemain pemain) throws SQLException {
        String sql = "INSERT INTO akuarium(id_pemain, id_jenis_ikan, berat, panjang, status) "
                   + "VALUES (?, ?, ?, ?, 'KERANJANG')";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pemain.getId());
            ps.setInt(2, ikan.getJenis().getId());
            ps.setDouble(3, ikan.getBerat());
            ps.setDouble(4, ikan.getPanjang());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ikan.setIdAkuarium(keys.getInt(1));
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Ikan gagal disimpan");
    }

    public void hapus(int idAkuarium) throws SQLException {
        String sql = "DELETE FROM akuarium WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAkuarium);
            ps.executeUpdate();
        }
    }

    public ArrayList<Ikan> daftarByStatus(Pemain pemain, String status) throws SQLException {
        ArrayList<Ikan> hasil = new ArrayList<>();
        String sql = "SELECT a.id AS id_akuarium, a.berat AS berat_ikan, a.panjang AS panjang_ikan, "
                   + "       j.*, l.nama AS nama_lokasi "
                   + "FROM akuarium a "
                   + "JOIN jenis_ikan j ON a.id_jenis_ikan = j.id "
                   + "JOIN lokasi l ON j.id_lokasi = l.id "
                   + "WHERE a.id_pemain = ? AND a.status = ? "
                   + "ORDER BY a.id";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pemain.getId());
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Lokasi lokasi = new Lokasi(rs.getInt("id_lokasi"), rs.getString("nama_lokasi"));
                    JenisIkan jenis = IkanDAO.dariBaris(rs);
                    hasil.add(lokasi.buatIkan(rs.getInt("id_akuarium"), jenis,
                                              rs.getDouble("berat_ikan"), rs.getDouble("panjang_ikan")));
                }
            }
        }
        return hasil;
    }

    public int jual(Pemain pemain, List<Ikan> daftar) throws SQLException {
        if (daftar.isEmpty()) {
            return 0;
        }
        int total = 0;
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                for (Ikan ikan : daftar) {
                    if (ubahStatus(c, ikan, pemain, TERJUAL) != 1) {
                        throw new SQLException(ikan.getNama() + " tidak ada di keranjang");
                    }
                    total += ikan.getHargaJual();
                }
                String sql = "UPDATE pemain SET uang = uang + ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, total);
                    ps.setInt(2, pemain.getId());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
        pemain.tambahUang(total);
        return total;
    }

    public void pindahKoleksi(Pemain pemain, List<Ikan> daftar) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                for (Ikan ikan : daftar) {
                    if (ubahStatus(c, ikan, pemain, KOLEKSI) != 1) {
                        throw new SQLException(ikan.getNama() + " tidak ada di keranjang");
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private int ubahStatus(Connection c, Ikan ikan, Pemain pemain, String statusBaru) throws SQLException {
        String sql = "UPDATE akuarium SET status = ? WHERE id = ? AND id_pemain = ? AND status = 'KERANJANG'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, ikan.getIdAkuarium());
            ps.setInt(3, pemain.getId());
            return ps.executeUpdate();
        }
    }
}
