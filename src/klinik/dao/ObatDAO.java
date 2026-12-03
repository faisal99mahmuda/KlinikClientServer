package klinik.dao;

import klinik.model.Obat;
import java.util.List;

// DAO kedua - bukti kalau DAO-nya bukan cuma 1 tabel, tapi pola untuk semua tabel
public interface ObatDAO {
    List<Obat> getAll() throws Exception;
    List<Obat> getStokKritis() throws Exception; // stok < 10 = merah
    boolean restock(int id, int tambah) throws Exception;
    boolean insert(Obat o) throws Exception;
}
