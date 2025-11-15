package keuanganpribadi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {
    private DefaultListModel<Transaction> model;
    private JList<Transaction> listTransaksi;

    private JTextField txtTanggal;
    private JTextArea txtDeskripsi;
    private JTextField txtJumlah;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnClear;

    public MainFrame() {
        setTitle("Keuangan Pribadi - Radit");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 520);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        // Root panel with padding
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        add(root);

        // Header
        JLabel header = new JLabel("Aplikasi Keuangan Pribadi");
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Left: form panel
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        left.setBackground(new Color(248, 249, 250));

        // Tanggal
        JLabel lblTanggal = new JLabel("Tanggal (yyyy-MM-dd)");
        lblTanggal.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(lblTanggal);
        txtTanggal = new JTextField();
        txtTanggal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        left.add(txtTanggal);
        left.add(Box.createRigidArea(new Dimension(0, 8)));

        // Deskripsi
        JLabel lblDeskripsi = new JLabel("Deskripsi");
        lblDeskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(lblDeskripsi);
        txtDeskripsi = new JTextArea(4, 20);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        JScrollPane spDesc = new JScrollPane(txtDeskripsi);
        spDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        left.add(spDesc);
        left.add(Box.createRigidArea(new Dimension(0, 8)));

        // Jumlah
        JLabel lblJumlah = new JLabel("Jumlah (angka tanpa tanda)");
        lblJumlah.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(lblJumlah);
        txtJumlah = new JTextField();
        txtJumlah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        left.add(txtJumlah);
        left.add(Box.createRigidArea(new Dimension(0, 12)));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(1, 4, 8, 0));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnClear = new JButton("Clear");

        btnPanel.add(btnTambah);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnClear);
        left.add(btnPanel);

        // Right: list panel
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        right.setBackground(Color.WHITE);

        JLabel lblList = new JLabel("Daftar Transaksi");
        lblList.setFont(new Font("SansSerif", Font.BOLD, 16));
        right.add(lblList, BorderLayout.NORTH);

        model = new DefaultListModel<>();
        listTransaksi = new JList<>(model);
        listTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listTransaksi.setVisibleRowCount(10);
        listTransaksi.setCellRenderer(new TransactionCellRenderer());

        JScrollPane spList = new JScrollPane(listTransaksi);
        right.add(spList, BorderLayout.CENTER);

        // Split pane to separate form and list
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(360);
        split.setResizeWeight(0.5);
        root.add(split, BorderLayout.CENTER);

        // Footer: info
        JLabel footer = new JLabel("Radit - Aplikasi Keuangan Pribadi | Tambah, Ubah, Hapus entri");
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 12));
        root.add(footer, BorderLayout.SOUTH);

        // Event handlers
        btnTambah.addActionListener(e -> tambahTransaksi());
        btnUbah.addActionListener(e -> ubahTransaksi());
        btnHapus.addActionListener(e -> hapusTransaksi());
        btnClear.addActionListener(e -> clearForm());

        listTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    // Double click => edit quick
                    loadSelectedToForm();
                } else if (e.getClickCount() == 1) {
                    loadSelectedToForm();
                }
            }
        });

        // Small keyboard shortcuts
        txtJumlah.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '.' && c != '\b') {
                    e.consume();
                }
            }
        });
    }

    private void tambahTransaksi() {
        try {
            String tanggal = txtTanggal.getText().trim();
            String deskripsi = txtDeskripsi.getText().trim();
            if (tanggal.isEmpty() || deskripsi.isEmpty() || txtJumlah.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua field harus diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double jumlah = Double.parseDouble(txtJumlah.getText().replaceAll(",", ""));
            Transaction t = new Transaction(tanggal, deskripsi, jumlah);
            model.addElement(t);
            clearForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahTransaksi() {
        int idx = listTransaksi.getSelectedIndex();
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Transaction t = model.get(idx);
            String tanggal = txtTanggal.getText().trim();
            String deskripsi = txtDeskripsi.getText().trim();
            double jumlah = Double.parseDouble(txtJumlah.getText().replaceAll(",", ""));

            t.setTanggal(tanggal);
            t.setDeskripsi(deskripsi);
            t.setJumlah(jumlah);

            // force list repaint
            listTransaksi.repaint();
            clearForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusTransaksi() {
        int idx = listTransaksi.getSelectedIndex();
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus transaksi ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            model.remove(idx);
            clearForm();
        }
    }

    private void loadSelectedToForm() {
        Transaction t = listTransaksi.getSelectedValue();
        if (t != null) {
            txtTanggal.setText(t.getTanggal());
            txtDeskripsi.setText(t.getDeskripsi());
            txtJumlah.setText(String.valueOf(t.getJumlah()));
        }
    }

    private void clearForm() {
        txtTanggal.setText("");
        txtDeskripsi.setText("");
        txtJumlah.setText("");
        listTransaksi.clearSelection();
    }

    // Custom renderer to show transactions nicely
    private static class TransactionCellRenderer extends JPanel implements ListCellRenderer<Transaction> {
        private JLabel lblLine1 = new JLabel();
        private JLabel lblLine2 = new JLabel();

        public TransactionCellRenderer() {
            setLayout(new BorderLayout(4, 4));
            lblLine1.setFont(new Font("SansSerif", Font.BOLD, 13));
            lblLine2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            add(lblLine1, BorderLayout.NORTH);
            add(lblLine2, BorderLayout.SOUTH);
            setBorder(new EmptyBorder(6, 6, 6, 6));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Transaction> list, Transaction value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value != null) {
                lblLine1.setText(value.getTanggal() + " — " + value.getDeskripsi());
                lblLine2.setText(String.format("Rp %, .2f", value.getJumlah()).replaceAll(", ", ","));
            } else {
                lblLine1.setText("");
                lblLine2.setText("");
            }

            if (isSelected) {
                setBackground(new Color(220, 235, 252));
            } else {
                setBackground(Color.WHITE);
            }
            return this;
        }
    }
}
