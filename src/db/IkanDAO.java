package db;

import model.JenisIkan;
import model.Lokasi;
import java.sql.*;
import java.util.ArrayList;

public class IkanDAO {

    public ArrayList<Lokasi> ambilSemuaLokasi() throws SQLException {
        ArrayList<Lokasi> hasil = new ArrayList<>();
        String sql = "SELECT id, nama FROM lokasi ORDER BY id";
        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(new Lokasi(rs.getInt("id"), rs.getString("nama")));
            }
        }
        for (Lokasi lokasi : hasil) {
            lokasi.setDaftarJenis(ambilJenisByLokasi(lokasi.getId()));
        }
        return hasil;
    }

    public ArrayList<JenisIkan> ambilJenisByLokasi(int idLokasi) throws SQLException {
        ArrayList<JenisIkan> daftar = new ArrayList<>();
        String sql = "SELECT * FROM jenis_ikan WHERE id_lokasi = ? ORDER BY bintang, id";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idLokasi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(dariBaris(rs));
                }
            }
        }
        return daftar;
    }

    static JenisIkan dariBaris(ResultSet rs) throws SQLException {
        return new JenisIkan(rs.getInt("id"), rs.getInt("id_lokasi"), rs.getString("nama_ikan"),
                             rs.getInt("bintang"),
                             rs.getDouble("berat_min"), rs.getDouble("berat_max"),
                             rs.getDouble("panjang_min"), rs.getDouble("panjang_max"),
                             rs.getInt("harga_dasar"));
    }
}
