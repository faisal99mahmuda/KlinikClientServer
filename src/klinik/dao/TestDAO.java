package klinik.dao;

public class TestDAO {
    public static void main(String[] args) {
        try {
            PasienDAO dao = DAOFactory.getPasienDAO();
            System.out.println("Jumlah pasien: " + dao.getAll().size());

            ObatDAO obatDao = DAOFactory.getObatDAO();
            System.out.println("Jumlah obat: " + obatDao.getAll().size());
            System.out.println("Obat stok kritis: " + obatDao.getStokKritis().size());

            System.out.println("DAO BERHASIL JALAN!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}