package klinik.dao;

import klinik.model.Pasien;
import java.util.List;

// DAO = Data Access Object
// Tugasnya CUMA 1: ngomong ke database (SELECT, INSERT, UPDATE, DELETE)
// MainFrame / ClientHandler DILARANG nulis SQL langsung, harus lewat sini.
// Ini yang bikin project lu disebut DAO.
public interface PasienDAO {
    List<Pasien> getAll() throws Exception;
    Pasien getById(int id) throws Exception;
    Pasien getByNIK(String nik) throws Exception;
    boolean insert(Pasien p) throws Exception;
    boolean update(Pasien p) throws Exception;
    boolean delete(int id) throws Exception;
}
