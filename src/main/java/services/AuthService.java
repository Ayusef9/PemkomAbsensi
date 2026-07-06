/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import absensi.User;
import absensi.dao.GenericDAO;
import gui.KaryawanPanel; 
import gui.Loginn;
import services.I18nService;
import absensi.config.SecurityUtils;
import com.mongodb.client.model.Filters;
import gui.Adminpage;
import java.awt.Frame;
import javax.swing.JOptionPane;
import java.time.LocalDateTime;
/**
 *
 * @author Lenovo
 */
public class AuthService {
     // Inisialisasi DAO untuk koleksi "users" [8]
    private final GenericDAO<User> userDAO = new GenericDAO<>("users", User.class);
    
    /**
     * Melakukan proses login dengan memvalidasi kredensial (Sub-CPMK 4) [5].
     *
     * @param username
     * @param plainPassword
     * @param login
     */
    public void login(String username, String plainPassword, Loginn login) {
        // 1. Mengubah password input menjadi hash SHA-256 untuk keamanan [2]
        String hashedInput = SecurityUtils.getHash(plainPassword, SecurityUtils.SHA_256);

        // 2. Mencari user di database berdasarkan username DAN password hash [7, 9]
        User user = userDAO.findOne(Filters.and(
                Filters.eq("username", username),
                Filters.eq("password", hashedInput)
        ));

        // 3. Validasi hasil pencarian
        if (user != null) {
            // Update waktu login terakhir
            user.setLastLogin(LocalDateTime.now());
            userDAO.update(Filters.eq("username", username), user);

            // Berhasil: Masuk ke Halaman Admin
            JOptionPane.showMessageDialog(null,
            I18nService.get("ui.login.success") + ", " + user.getFullname());
            Adminpage admPage = Adminpage.getInstance();
            admPage.setLocationRelativeTo(null);
            admPage.setExtendedState(Frame.MAXIMIZED_BOTH);
            admPage.setVisible(true);

            login.dispose();   // atau login.setVisible(false);
        } else {
            // Gagal: Notifikasi Error
            JOptionPane.showMessageDialog(
        null,
        I18nService.get("ui.login.wrongpwd"),
        I18nService.get("ui.login.faillogin"),
        JOptionPane.ERROR_MESSAGE
);
        }
    }

    /**
     * Metode untuk menambahkan user/admin baru ke database. Implementasi sesuai
     * target SPRINT 3 untuk pengamanan kredensial [2].
     *
     * @param fullname Nama lengkap user
     * @param username Username untuk login
     * @param plainPassword Password mentah (akan di-hash otomatis)
     */
    public void registerUser(String fullname, String username, String plainPassword) {
        // 1. Proses Hashing: Mengamankan password mentah menggunakan SHA-256 [1]
        String hashedPassword = SecurityUtils.getHash(plainPassword, SecurityUtils.SHA_256);

        // 2. Instansiasi Objek: Membuat objek User baru dengan password yang sudah di-hash
        // lastLogin disetel null karena user baru belum pernah masuk sistem
        User newUser = new User(fullname, username, hashedPassword, null);

        // 3. Operasi Create: Menyimpan dokumen user ke koleksi MongoDB melalui GenericDAO [3], [4]
        try {
            userDAO.save(newUser);} catch (Exception e) {
            JOptionPane.showMessageDialog(
            null,I18nService.get("ui.user.registerfailed") + " : " + e.getMessage()
    );
}
}   

}   

