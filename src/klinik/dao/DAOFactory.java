package klinik.dao;

// Factory = tempat ngambil DAO-nya, biar MainFrame / ClientHandler tidak new langsung
// Contoh pakai: PasienDAO dao = DAOFactory.getPasienDAO();
public class DAOFactory {
    public static PasienDAO getPasienDAO() {
        return new PasienDAOImpl();
    }
    public static ObatDAO getObatDAO() {
        return new ObatDAOImpl();
    }
}
