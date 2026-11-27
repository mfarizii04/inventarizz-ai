package com.rizzkkonen.inventarizz.view;

import com.rizzkkonen.inventarizz.controller.RequestAsetController;
import com.rizzkkonen.inventarizz.model.RequestAset;
import com.rizzkkonen.inventarizz.model.User;
import java.awt.*;
import java.awt.event.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PanelRequestAset extends JPanel {

    private JTextField txtNamaBarang, txtJumlah, txtSearch;
    private JComboBox<String> cmbKategori;
    private JTextArea txtAlasan;
    private JButton btnAjukan, btnClear;
    private JButton btnApprove, btnReject, btnPrev, btnNext;
    private JLabel lblPageInfo;
    private JTable tblRequest;
    private DefaultTableModel tableModel;

    private final RequestAsetController requestController = new RequestAsetController();
    private final User currentUser;
    private final boolean isAdmin;

    private int selectedRequestId = -1;
    private String selectedStatus = "";
    private int currentPage = 1;
    private final int limit = 10;

    public PanelRequestAset(User currentUser, boolean isAdmin) {
        this.currentUser = currentUser;
        this.isAdmin = isAdmin;
        initComponentsCustom();
        loadData();
    }

    private void initComponentsCustom() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 246, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header Judul
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel(isAdmin
                ? "Persetujuan Request Barang Baru (Admin)"
                : "Pengajuan Request Barang Baru ke Admin");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(44, 62, 80));
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // Panel Form Input Pengajuan (Hanya tampil jika role User/Staff)
        if (!isAdmin) {
            JPanel formCard = new JPanel(new GridBagLayout());
            formCard.setBackground(Color.WHITE);
            formCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 223, 230)),
                    new EmptyBorder(15, 15, 15, 15)
            ));
            formCard.setPreferredSize(new Dimension(340, 0));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 5, 6, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;

            gbc.gridx = 0; gbc.gridy = 0;
            formCard.add(new JLabel("Nama Barang / Perangkat:"), gbc);
            gbc.gridy = 1;
            txtNamaBarang = new JTextField();
            txtNamaBarang.setPreferredSize(new Dimension(200, 30));
            formCard.add(txtNamaBarang, gbc);

            gbc.gridy = 2;
            formCard.add(new JLabel("Kategori:"), gbc);
            gbc.gridy = 3;
            cmbKategori = new JComboBox<>(new String[]{"Hardware", "Software", "Networking", "Aksesoris", "Server"});
            cmbKategori.setPreferredSize(new Dimension(200, 30));
            formCard.add(cmbKategori, gbc);

            gbc.gridy = 4;
            formCard.add(new JLabel("Jumlah Unit:"), gbc);
            gbc.gridy = 5;
            txtJumlah = new JTextField("1");
            txtJumlah.setPreferredSize(new Dimension(200, 30));
            formCard.add(txtJumlah, gbc);

            gbc.gridy = 6;
            formCard.add(new JLabel("Alasan Kebutuhan:"), gbc);
            gbc.gridy = 7;
            txtAlasan = new JTextArea(4, 20);
            txtAlasan.setLineWrap(true);
            txtAlasan.setWrapStyleWord(true);
            formCard.add(new JScrollPane(txtAlasan), gbc);

            gbc.gridy = 8;
            JPanel btnFormPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            btnFormPanel.setOpaque(false);

            btnAjukan = new JButton("Ajukan Request");
            btnAjukan.setBackground(new Color(40, 167, 69));
            btnAjukan.setForeground(Color.WHITE);
            btnAjukan.setFocusPainted(false);
            btnAjukan.addActionListener(e -> prosesAjukan());

            btnClear = new JButton("Clear");
            btnClear.setFocusPainted(false);
            btnClear.addActionListener(e -> clearForm());

            btnFormPanel.add(btnAjukan);
            btnFormPanel.add(btnClear);
            formCard.add(btnFormPanel, gbc);

            gbc.gridy = 9; gbc.weighty = 1.0;
            formCard.add(new JLabel(), gbc);

            add(formCard, BorderLayout.WEST);
        }

        // Panel Kanan: Pencarian, Tabel Riwayat/Persetujuan & Paginasi
        JPanel tableCard = new JPanel(new BorderLayout(10, 10));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 223, 230)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel topTablePanel = new JPanel(new BorderLayout(10, 0));
        topTablePanel.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Cari Request:"));
        txtSearch = new JTextField(18);
        txtSearch.setPreferredSize(new Dimension(200, 30));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                currentPage = 1;
                loadData();
            }
        });
        searchPanel.add(txtSearch);
        topTablePanel.add(searchPanel, BorderLayout.WEST);

        if (isAdmin) {
            JPanel adminBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            adminBtnPanel.setOpaque(false);

            btnApprove = new JButton("Approve & Masuk ke Aset IT");
            btnApprove.setBackground(new Color(40, 167, 69));
            btnApprove.setForeground(Color.WHITE);
            btnApprove.setFocusPainted(false);
            btnApprove.addActionListener(e -> prosesApprove());

            btnReject = new JButton("Reject");
            btnReject.setBackground(new Color(220, 53, 69));
            btnReject.setForeground(Color.WHITE);
            btnReject.setFocusPainted(false);
            btnReject.addActionListener(e -> prosesReject());

            adminBtnPanel.add(btnApprove);
            adminBtnPanel.add(btnReject);
            topTablePanel.add(adminBtnPanel, BorderLayout.EAST);
        }

        tableCard.add(topTablePanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Pemohon", "Nama Barang", "Kategori", "Jumlah", "Alasan Kebutuhan", "Status", "Waktu Request"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblRequest = new JTable(tableModel);
        tblRequest.setRowHeight(28);
        tblRequest.getTableHeader().setBackground(new Color(44, 62, 80));
        tblRequest.getTableHeader().setForeground(Color.WHITE);
        tblRequest.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        tblRequest.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblRequest.getSelectedRow();
                if (row != -1) {
                    selectedRequestId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    selectedStatus = tableModel.getValueAt(row, 6).toString();
                }
            }
        });

        tableCard.add(new JScrollPane(tblRequest), BorderLayout.CENTER);

        // Paginasi Bawah
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        paginationPanel.setOpaque(false);
        btnPrev = new JButton("<< Prev");
        btnNext = new JButton("Next >>");
        lblPageInfo = new JLabel("Halaman 1 dari 1");

        btnPrev.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadData();
            }
        });
        btnNext.addActionListener(e -> {
            currentPage++;
            loadData();
        });

        paginationPanel.add(btnPrev);
        paginationPanel.add(lblPageInfo);
        paginationPanel.add(btnNext);
        tableCard.add(paginationPanel, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    public void loadData() {
        tableModel.setRowCount(0);
        selectedRequestId = -1;
        selectedStatus = "";

        String kw = txtSearch != null ? txtSearch.getText().trim() : "";
        int uid = currentUser != null ? currentUser.getUserId() : 0;
        int offset = (currentPage - 1) * limit;

        long totalData = requestController.countRequests(isAdmin, uid, kw);
        int totalPages = (int) Math.ceil((double) totalData / limit);
        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        List<RequestAset> list = requestController.getRequests(isAdmin, uid, kw, offset, limit);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");

        for (RequestAset r : list) {
            String pemohon = r.getUser() != null ? r.getUser().getUser() : "-";
            String waktu = r.getWaktuRequest() != null ? sdf.format(r.getWaktuRequest()) : "-";
            tableModel.addRow(new Object[]{
                r.getId(),
                pemohon,
                r.getNamaBarang(),
                r.getKategori(),
                r.getJumlah(),
                r.getAlasanKebutuhan(),
                r.getStatus(),
                waktu
            });
        }

        lblPageInfo.setText("Halaman " + currentPage + " dari " + totalPages + " (" + totalData + " data)");
        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);
    }

    private void prosesAjukan() {
        if (txtNamaBarang.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama barang wajib diisi!");
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah unit harus berupa angka lebih dari 0!");
            return;
        }

        RequestAset req = new RequestAset();
        req.setUser(currentUser);
        req.setNamaBarang(txtNamaBarang.getText().trim());
        req.setKategori(cmbKategori.getSelectedItem().toString());
        req.setJumlah(jumlah);
        req.setAlasanKebutuhan(txtAlasan.getText().trim());
        req.setStatus("PENDING");
        req.setWaktuRequest(new Timestamp(System.currentTimeMillis()));

        if (requestController.saveRequest(req)) {
            JOptionPane.showMessageDialog(this, "Request barang berhasil diajukan ke Admin!");
            clearForm();
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan request barang.");
        }
    }

    private void prosesApprove() {
        if (selectedRequestId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris request di tabel terlebih dahulu!");
            return;
        }
        if (!"PENDING".equalsIgnoreCase(selectedStatus)) {
            JOptionPane.showMessageDialog(this, "Hanya request berstatus PENDING yang dapat disetujui!");
            return;
        }

        String kodeAset = JOptionPane.showInputDialog(this, "Masukkan Kode Aset Baru (contoh: AST-NEW-001):");
        if (kodeAset == null || kodeAset.trim().isEmpty()) return;

        String lokasi = JOptionPane.showInputDialog(this, "Masukkan Lokasi Penempatan Aset:");
        if (lokasi == null || lokasi.trim().isEmpty()) return;

        if (requestController.approveRequest(selectedRequestId, kodeAset.trim(), lokasi.trim())) {
            JOptionPane.showMessageDialog(this, "Request disetujui dan otomatis ditambahkan ke Manajemen Aset IT!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyetujui request barang.");
        }
    }

    private void prosesReject() {
        if (selectedRequestId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris request di tabel terlebih dahulu!");
            return;
        }
        if (!"PENDING".equalsIgnoreCase(selectedStatus)) {
            JOptionPane.showMessageDialog(this, "Hanya request berstatus PENDING yang dapat ditolak!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menolak pengajuan barang ini?",
                "Konfirmasi Penolakan", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && requestController.rejectRequest(selectedRequestId)) {
            JOptionPane.showMessageDialog(this, "Pengajuan barang telah ditolak.");
            loadData();
        }
    }

    private void clearForm() {
        if (txtNamaBarang != null) txtNamaBarang.setText("");
        if (cmbKategori != null) cmbKategori.setSelectedIndex(0);
        if (txtJumlah != null) txtJumlah.setText("1");
        if (txtAlasan != null) txtAlasan.setText("");
    }
}