/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui.panel;

import gui.Adminpage;
import gui.AttendancePage;
import gui.KaryawanPanel;
import gui.Settings;
import services.I18nService;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SidebarMainMenu extends JPanel implements I18nService.I18nChangeListener {

    private final Color SIDEBAR_BG = new Color(30, 41, 59);
    private final Color MENU_BG = new Color(51, 65, 85);
    private final Color SUBMENU_BG = new Color(15, 23, 42);
    private final Color HOVER_BG = new Color(37, 99, 235);
    private final Color ACTIVE_BG = new Color(59, 130, 246);
    private final Color TEXT_COLOR = Color.WHITE;

    private JButton activeButton = null;

    private final List<I18nButtonRef> localizedButtons = new ArrayList<>();

    private static class I18nButtonRef {

        JButton button;
        String key;

        I18nButtonRef(JButton button, String key) {
            this.button = button;
            this.key = key;
        }
    }

    public SidebarMainMenu() {

        setPreferredSize(new Dimension(260, 0));
        setBackground(new Color(33, 37, 41));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // DATA MASTER
        add(createAccordion(
                "ui.sidebar.masterdata",
                new String[]{
                    "ui.sidebar.employee",
                    "ui.sidebar.log",
                    "ui.sidebar.user"
                }
        ));

        // ATTENDANCE
        add(createAccordion(
                "ui.sidebar.attendance",
                new String[]{
                    "ui.sidebar.kiosk",
                    "ui.sidebar.history",
                    "ui.sidebar.analytics"
                }
        ));

        // SETTINGS
        add(createAccordion(
                "ui.sidebar.settings",
                new String[]{
                    "ui.sidebar.general"
                }
        ));

        // REPORT
        add(createAccordion(
                "ui.sidebar.report",
                new String[]{
                    "ui.sidebar.reportlog",
                    "ui.sidebar.performance"
                }
        ));

        add(Box.createVerticalGlue());

        updateMenuTexts();

        I18nService.registerListener(this);
    }

    private JPanel createAccordion(String headerKey, String[] menuKeys) {

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(new Color(33,37,41));

        JButton header = new JButton(headerKey);

        header.setFocusPainted(false);
        header.setBackground(MENU_BG);
        header.setForeground(TEXT_COLOR);
        header.setHorizontalAlignment(SwingConstants.LEFT);
        header.setBorder(new EmptyBorder(15,15,15,15));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE,50));

        localizedButtons.add(new I18nButtonRef(header, headerKey));

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(SIDEBAR_BG);

        for(String menuKey : menuKeys){

            JButton btn = new JButton(menuKey);

            btn.setFocusPainted(false);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));
            btn.setBackground(SUBMENU_BG);
            btn.setForeground(TEXT_COLOR);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(new EmptyBorder(10,20,10,10));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            localizedButtons.add(new I18nButtonRef(btn, menuKey));

            btn.addMouseListener(new java.awt.event.MouseAdapter(){

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e){
                    if(activeButton!=btn)
                        btn.setBackground(HOVER_BG);
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e){
                    if(activeButton!=btn)
                        btn.setBackground(SUBMENU_BG);
                }

            });

            btn.addActionListener(e->{

                switch(menuKey){

                    case "ui.sidebar.employee":
                        showPage(new KaryawanPanel());
                        break;

                    case "ui.sidebar.kiosk":
                        showPage(new AttendancePage());
                        break;

                    case "ui.sidebar.general":
                        showPage(new Settings());
                        break;

                    default:
                        JOptionPane.showMessageDialog(this,
                                "Menu belum tersedia");
                        break;
                }

                if(activeButton!=null){
                    activeButton.setBackground(SUBMENU_BG);
                }

                activeButton=btn;
                btn.setBackground(ACTIVE_BG);

            });

            body.add(btn);

        }

        body.setVisible(false);

        header.addActionListener(e->{
            body.setVisible(!body.isVisible());
            container.revalidate();
            container.repaint();
        });

        container.add(header);
        container.add(body);

        return container;

    }

    private void updateMenuTexts(){

        for(I18nButtonRef ref : localizedButtons){
            ref.button.setText(I18nService.get(ref.key));
        }

    }

    private void showPage(Component comp){

        switch(comp){

            case JPanel pnl ->{
                Adminpage.appContentPane.removeAll();
                Adminpage.appContentPane.add(pnl,BorderLayout.CENTER);
                Adminpage.appContentPane.revalidate();
                Adminpage.appContentPane.repaint();
            }

            case JFrame frm ->{

                JFrame mainFrame=(JFrame)SwingUtilities.getWindowAncestor(this);

                if(mainFrame!=null){
                    mainFrame.dispose();
                }

                frm.setExtendedState(Frame.MAXIMIZED_BOTH);
                frm.setVisible(true);

            }

            default -> {}

        }

    }

    @Override
    public void onLanguageChanged() {

        SwingUtilities.invokeLater(() -> {

            updateMenuTexts();

            revalidate();
            repaint();

        });

    }

}
