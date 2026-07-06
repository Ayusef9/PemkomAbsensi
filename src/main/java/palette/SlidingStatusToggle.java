/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package palette;
import services.I18nService;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JToggleButton;

/**
 *
 * @author Lenovo
 */
public class SlidingStatusToggle extends JToggleButton  {
     // Tema warna dark-mode disesuaikan dengan Bootstrap modern
    private final Color COLOR_BG = new Color(39, 45, 54);            // Background wadah abu-abu gelap
    private final Color COLOR_SLIDER_MASUK = new Color(97,103,122);    
    private final Color COLOR_SLIDER_PULANG = new Color(97,103,122);   

    private final int cornerRadius = 24; // Membuat bentuk kapsul/pil yang halus

    public SlidingStatusToggle() {
        super();

        // Matikan render bawaan agar tidak merusak custom painting kita
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);

        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(new Font("SansSerif", Font.BOLD, 14));

        // Memicu gambar ulang (repaint) setiap kali status tombol berubah klik
        addActionListener(e -> repaint());
}
    public void setStatusByString(String status) {
        if (I18nService.get("ui.status.out").equalsIgnoreCase(status)) {
            this.setSelected(true);  // Geser ke Kanan (Pulang)
        } else {
            this.setSelected(false); // Geser ke Kiri (Masuk)
        }
        repaint(); 
    }

    /**
     * Mengambil status saat ini dalam bentuk String
     * @return 
     */
    public String getStatusString() {
       return isSelected() ? I18nService.get("ui.status.out") : I18nService.get("ui.status.in");  
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // Mengaktifkan anti-aliasing agar teks dan sudut membulat tidak pecah
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int margin = 5; // Jarak/Padding antara slider dalam dengan pembungkus luar
        int sliderWidth = (w / 2) - margin;
        int sliderHeight = h - (margin * 2);

        // Status penentu: false = Kiri (Masuk), true = Kanan (Pulang)
        boolean isPulangActive = isSelected();

        // 1. GAMBAR BACKGROUND UTAMA (Kapsul Abu-abu)
        g2.setColor(COLOR_BG);
        g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);

        // 2. GAMBAR SLIDER HIT (Kotak Indikator Bergeser)
        // Jika PULANG aktif, taruh slider di sisi Kanan, jika tidak di sisi Kiri
        int sliderX = isPulangActive ? (w / 2) : margin;

        // Warnai slider: Merah jika di Kanan (Pulang), Hijau jika di Kiri (Masuk)
        g2.setColor(isPulangActive ? COLOR_SLIDER_PULANG : COLOR_SLIDER_MASUK);
        g2.fillRoundRect(sliderX, margin, sliderWidth, sliderHeight, cornerRadius - 6, cornerRadius - 6);

        // 3. TATA LETAK TEKS ("Masuk" di Kiri & "Pulang" di Kanan)
        FontMetrics fm = g2.getFontMetrics();
        int textY = (h / 2) + (fm.getAscent() / 2) - 2; // Sumbu Y presisi di tengah vertikal

        // Teks Sisi Kiri -> MASUK
        String textLeft = I18nService.get("ui.status.in");
        int textLeftX = (w / 4) - (fm.stringWidth(textLeft) / 2); // Presisi tengah di area kiri

        // Jika aktif di kiri, teks berwarna putih terang. Jika tidak, abu-abu redup.
        g2.setColor(!isPulangActive ? Color.WHITE : new Color(130, 135, 145));
        g2.drawString(textLeft, textLeftX, textY);

        // Teks Sisi Kanan -> PULANG
        String textRight = I18nService.get("ui.status.out");
        int textRightX = ((w / 4) * 3) - (fm.stringWidth(textRight) / 2); // Presisi tengah di area kanan

        // Jika aktif di kanan, teks berwarna putih terang. Jika tidak, abu-abu redup.
        g2.setColor(isPulangActive ? Color.WHITE : new Color(130, 135, 145));
        g2.drawString(textRight, textRightX, textY);

        g2.dispose();
    }
}
