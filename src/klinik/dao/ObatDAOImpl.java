package klinik.dao;

import klinik.model.Obat;
import klinik.server.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// FIX V2 - Sesuai Database.java lu: Obat pakai field public (o.nama, o.stok, o.harga)
public class ObatDAOImpl implements ObatDAO {
    private Connection getConn() throws Exception {
        return Database.getConnection();
    }

    private Obat mapRow(ResultSet rs) throws Exception {
        Obat o = new Obat();
        o.id = rs.getInt("id");
        o.nama = rs.getString("nama");
        o.stok = rs.getInt("stok");
        o.harga = rs.getInt("harga");
        return o;
    }

    @Override
    public List<Obat> getAll() throws Exception {
        List<Obat> list = new ArrayList<>();
        String sql = "SELECT * FROM obat ORDER BY nama ASC";
        try (Connection c = getConn(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    @Override
    public List<Obat> getStokKritis() throws Exception {
        List<Obat> list = new ArrayList<>();
        String sql = "SELECT * FROM obat WHERE stok < 10";
        try (Connection c = getConn(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    @Override
    public boolean restock(int id, int tambah) throws Exception {
        String sql = "UPDATE obat SET stok = stok + ? WHERE id = ?";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tambah);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean insert(Obat o) throws Exception {
        String sql = "INSERT INTO obat (nama, stok, harga) VALUES (?,?,?)";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.nama);
            ps.setInt(2, o.stok);
            ps.setInt(3, o.harga);
            return ps.executeUpdate() > 0;
        }
    }
}
