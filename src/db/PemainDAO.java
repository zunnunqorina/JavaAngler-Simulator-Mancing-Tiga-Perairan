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

    public Pemain buatPemainUji() throws SQLException {
        ArrayList<Joran> joran = new JoranDAO().getAll();
        ArrayList<Umpan> umpan = new UmpanDAO().getAll();
        Pemain pemain = new Pemain(0, "Pemain Uji", 0, joran.get(0), umpan.get(0));
        simpan(pemain);
        return pemain;
    }
}
