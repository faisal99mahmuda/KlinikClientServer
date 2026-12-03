package klinik.dao;

import klinik.model.Pasien;
import klinik.server.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// FIX V2 - Sesuai Database.java lu: Pasien pakai field public (p.nama), BUKAN setter
// dan kolomnya lengkap: nama, nik, tgl_lahir, gender, telepon, alamat, darah, alergi
public class PasienDAOImpl implements PasienDAO {

    private Connection getConn() throws Exception {
        return Database.getConnection();
    }

    private Pasien mapRow(ResultSet rs) throws Exception {
        Pasien p = new Pasien();
        p.id = rs.getInt("id");
        p.nama = rs.getString("nama");
        p.nik = rs.getString("nik");
        try { p.tglLahir = String.valueOf(rs.getDate("tgl_lahir")); } catch (Exception e) { p.tglLahir = rs.getString("tgl_lahir"); }
        p.gender = rs.getString("gender");
        p.telepon = rs.getString("telepon");
        p.alamat = rs.getString("alamat");
        p.darah = rs.getString("darah");
        p.alergi = rs.getString("alergi");
        return p;
    }

    @Override
    public List<Pasien> getAll() throws Exception {
        List<Pasien> list = new ArrayList<>();
        String sql = "SELECT * FROM pasien ORDER BY id DESC";
        try (Connection c = getConn(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    @Override
    public Pasien getById(int id) throws Exception {
        String sql = "SELECT * FROM pasien WHERE id = ?";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    @Override
    public Pasien getByNIK(String nik) throws Exception {
        String sql = "SELECT * FROM pasien WHERE nik = ?";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nik);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    @Override
    public boolean insert(Pasien p) throws Exception {
        String sql = "INSERT INTO pasien(nama,nik,tgl_lahir,gender,telepon,alamat,darah,alergi) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.nama);
            ps.setString(2, p.nik);
            ps.setDate(3, java.sql.Date.valueOf(p.tglLahir));
            ps.setString(4, p.gender);
            ps.setString(5, p.telepon);
            ps.setString(6, p.alamat);
            ps.setString(7, p.darah);
            ps.setString(8, p.alergi);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Pasien p) throws Exception {
        String sql = "UPDATE pasien SET nama=?, nik=?, tgl_lahir=?, gender=?, telepon=?, alamat=?, darah=?, alergi=? WHERE id=?";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.nama);
            ps.setString(2, p.nik);
            ps.setDate(3, java.sql.Date.valueOf(p.tglLahir));
            ps.setString(4, p.gender);
            ps.setString(5, p.telepon);
            ps.setString(6, p.alamat);
            ps.setString(7, p.darah);
            ps.setString(8, p.alergi);
            ps.setInt(9, p.id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws Exception {
        String sql = "DELETE FROM pasien WHERE id = ?";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
