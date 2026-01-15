package view;

import dao.HoaDon2Dao;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import uitl.XDate;
import dao.ThongKeDao;
import entity.Auth;
import entity.HoaDon2;
import entity.ThongKe;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;

public class ThongKeView extends javax.swing.JInternalFrame {

    public static ThongKeView thongKeViewInstance; // tham chiếu để BanHangView gọi refresh
    private ThongKeDao thongKeDao = new ThongKeDao();
    List<ThongKe> lsTK = new ArrayList<>();
    private final Map<String, Integer> thongKeOptions = new LinkedHashMap<>();

    HoaDon2Dao dao = new HoaDon2Dao();
    List<HoaDon2> lsHD = new ArrayList<>();

    public ThongKeView() {
        initComponents();
        // Kiểm tra quyền ngay khi mở
        if (Auth.user == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập!");
            dispose(); // đóng cửa sổ
            return;
        }
        if (!(Auth.user.getMaChucVu().equals("CV000") || Auth.user.getMaChucVu().equals("CV001"))) {
            JOptionPane.showMessageDialog(this, "Bạn không có quyền truy cập thống kê!");
            dispose();
            return;
        }
        tblDoanhThu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && tblDoanhThu.getSelectedRow() != -1) {
                    int row = tblDoanhThu.getSelectedRow();
                    Object cellValue = tblDoanhThu.getValueAt(row, 0);

                    java.sql.Date sqlDate = null;
                    if (cellValue instanceof java.util.Date) {
                        sqlDate = new java.sql.Date(((java.util.Date) cellValue).getTime());
                    } else {
                        try {
                            java.util.Date utilDate = new SimpleDateFormat("yyyy-MM-dd").parse(cellValue.toString());
                            sqlDate = new java.sql.Date(utilDate.getTime());
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null, "Lỗi parse ngày: " + ex.getMessage());
                            return;
                        }
                    }

// gọi DAO lấy danh sách hóa đơn theo ngày
                    List<HoaDon2> list = dao.findByNgay(sqlDate);

// mở form hóa đơn với danh sách lọc
                    HoaDonView hoaDon = new HoaDonView(list);
                    hoaDon.setVisible(true);
                }
            }
        });

        btnLocDT.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadDoanhThu(); // gọi đúng hàm lọc theo spinner ngày
            }
        });

        clearTable(tblDoanhThu);
        thongKeViewInstance = this; // gán khi mở form
        loadAllThongKe();           // load dữ liệu ban đầu
        initCardLayout();
        initSpinners();
    }

    public void refresh() {
        loadAllThongKe();
    }

    // Khởi tạo JSpinner ngày
    private void initSpinners() {
        setupDateSpinner(spnTuNgayDT);
        setupDateSpinner(spnDenNgayDT);
        setupDateSpinner(spnTuNgaySP);
        setupDateSpinner(spnDenNgaySP);
        setupDateSpinner(spnTuNgayKH);
        setupDateSpinner(spnDenNgayKH);
    }
    // Doanh thu

    private void fillTableDoanhThu(List<ThongKe> list) {
        DefaultTableModel model = (DefaultTableModel) tblDoanhThu.getModel();
        model.setRowCount(0);
        for (ThongKe tk : list) {
            model.addRow(new Object[]{
                tk.getNgayTao(),
                tk.getSoDon(),
                tk.getSanPhamBanRa(),
                tk.getDoanhThu()
            });
        }
    }

// Tồn kho
    private void fillTableTonKho(List<ThongKe> list) {
        DefaultTableModel model = (DefaultTableModel) tblTonKho.getModel();
        model.setRowCount(0);
        for (ThongKe tk : list) {
            model.addRow(new Object[]{
                tk.getMaSanPham(),
                tk.getTenSanPham(),
                tk.getMauSac(),
                tk.getSize(),
                tk.getXuatXu(),
                tk.getSoLuong()
            });
        }
    }

// Sản phẩm bán chạy
    private void fillTableBanChay(List<ThongKe> list) {
        DefaultTableModel model = (DefaultTableModel) tblSanPhamBanChay.getModel();
        model.setRowCount(0);
        for (ThongKe tk : list) {
            model.addRow(new Object[]{
                tk.getMaSanPham(),
                tk.getTenSanPham(),
                tk.getSoLuongBan(),
                tk.getDoanhThuSanPham()
            });
        }
    }

// Khách hàng mua nhiều
    private void fillTableKhachHang(List<ThongKe> list) {
        DefaultTableModel model = (DefaultTableModel) tblKhachHangMuaNhieu.getModel();
        model.setRowCount(0);
        for (ThongKe tk : list) {
            model.addRow(new Object[]{
                tk.getMaKhachHang(),
                tk.getTenKhachHang(),
                tk.getSoDienThoai(),
                tk.getSoLanMua(),
                tk.getTongTienDaMua()
            });
        }
    }

    private void setupDateSpinner(JSpinner spinner) {
        spinner.setModel(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        spinner.setValue(new Date());
    }

    // ======== LOAD DATA ========
    private void loadDoanhThu() {
        Date tuNgay = (Date) spnTuNgayDT.getValue();
        Date denNgay = (Date) spnDenNgayDT.getValue();

        List<ThongKe> list = thongKeDao.getThongKeDoanhThu(tuNgay, denNgay);
        DefaultTableModel model = (DefaultTableModel) tblDoanhThu.getModel();
        model.setRowCount(0);

        for (ThongKe tk : list) {
            model.addRow(new Object[]{
                tk.getNgayTao(),
                tk.getSoDon(),
                tk.getSanPhamBanRa(),
                tk.getDoanhThu()
            });
        }
    }

    private void loadTonKho() {
        List<ThongKe> list = thongKeDao.getThongKeTonKho();
        DefaultTableModel model = (DefaultTableModel) tblTonKho.getModel();
        model.setRowCount(0);

        for (ThongKe tk : list) {
            model.addRow(new Object[]{
                tk.getMaSanPham(),
                tk.getTenSanPham(),
                tk.getMauSac(),
                tk.getSize(),
                tk.getXuatXu(),
                tk.getSoLuong()
            });
        }
    }

    private void loadSanPhamBanChay() {
        Date tuNgay = (Date) spnTuNgaySP.getValue();
        Date denNgay = (Date) spnDenNgaySP.getValue();

        List<ThongKe> list = thongKeDao.getSanPhamBanChay(tuNgay, denNgay);
        DefaultTableModel model = (DefaultTableModel) tblSanPhamBanChay.getModel();
        model.setRowCount(0);

        for (ThongKe tk : list) {
            model.addRow(new Object[]{
                tk.getMaSanPham(),
                tk.getTenSanPham(),
                tk.getSoLuongBan(),
                tk.getDoanhThuSanPham()
            });
        }
    }

    private void loadKhachHangMuaNhieu() {
        Date tuNgay = (Date) spnTuNgayKH.getValue();
        Date denNgay = (Date) spnDenNgayKH.getValue();

        List<ThongKe> list = thongKeDao.getKhachHangMuaNhieu(tuNgay, denNgay);
        DefaultTableModel model = (DefaultTableModel) tblKhachHangMuaNhieu.getModel();
        model.setRowCount(0);

        for (ThongKe tk : list) {
            model.addRow(new Object[]{
                tk.getMaKhachHang(),
                tk.getTenKhachHang(),
                tk.getSoDienThoai(),
                tk.getSoLanMua(),
                tk.getTongTienDaMua()
            });
        }
    }

// ==================== LOAD DATA ====================
    private void loadAllThongKe() {
        try {
            // Doanh thu
            List<ThongKe> doanhThu = thongKeDao.getDoanhThuTatCa();
            fillTableDoanhThu(doanhThu);

            // Sản phẩm bán chạy
            List<ThongKe> spBanChay = thongKeDao.getSanPhamBanChayTatCa();
            fillTableBanChay(spBanChay);

            // Khách hàng mua nhiều
            List<ThongKe> khMuaNhieu = thongKeDao.getKhachHangMuaNhieuTatCa();
            fillTableKhachHang(khMuaNhieu);

            // Tồn kho
            List<ThongKe> tonKho = thongKeDao.getThongKeTonKho();
            fillTableTonKho(tonKho);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi load thống kê: " + e.getMessage());
        }
    }

    private void clearTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
    }

    private void initCardLayout() {
        pnlContainer.setLayout(new CardLayout());
        pnlContainer.add(pnlDoanhThu, "pnlDoanhThu");
        pnlContainer.add(pnlTonKho, "pnlTonKho");
        pnlContainer.add(pnlSPBanChay, "pnlSPBanChay");
        pnlContainer.add(pnlKhMuaNhieu, "pnlKhMuaNhieu");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        btnDoanhThu = new javax.swing.JToggleButton();
        btnTonKho = new javax.swing.JToggleButton();
        btnSanPham = new javax.swing.JToggleButton();
        btnKhachHang = new javax.swing.JToggleButton();
        pnlContainer = new javax.swing.JPanel();
        pnlDoanhThu = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cboThongKe = new javax.swing.JComboBox<>();
        btnLocDT = new javax.swing.JToggleButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        spnTuNgayDT = new javax.swing.JSpinner();
        spnDenNgayDT = new javax.swing.JSpinner();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDoanhThu = new javax.swing.JTable();
        pnlTonKho = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        cboThongKeTonKho = new javax.swing.JComboBox<>();
        btnLocTon = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblTonKho = new javax.swing.JTable();
        pnlSPBanChay = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        cboThongKeSPBanChay = new javax.swing.JComboBox<>();
        spnTuNgaySP = new javax.swing.JSpinner();
        spnDenNgaySP = new javax.swing.JSpinner();
        btnLocSpBanChay = new javax.swing.JToggleButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblSanPhamBanChay = new javax.swing.JTable();
        pnlKhMuaNhieu = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        cboKhachHang = new javax.swing.JComboBox<>();
        spnTuNgayKH = new javax.swing.JSpinner();
        spnDenNgayKH = new javax.swing.JSpinner();
        btnLocKhMuaNhieu = new javax.swing.JToggleButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblKhachHangMuaNhieu = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(1003, 900));

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setText("THỐNG KÊ DOANH THU");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(269, 269, 269)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "THỐNG KÊ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N

        btnDoanhThu.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnDoanhThu.setText("Thống kê doanh thu");
        btnDoanhThu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDoanhThuActionPerformed(evt);
            }
        });

        btnTonKho.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnTonKho.setText("Thống kê tồn kho");
        btnTonKho.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTonKhoActionPerformed(evt);
            }
        });

        btnSanPham.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnSanPham.setText("Thống kê sản phẩm");
        btnSanPham.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSanPhamActionPerformed(evt);
            }
        });

        btnKhachHang.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnKhachHang.setText("Thống kê khách hàng");
        btnKhachHang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKhachHangActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(btnDoanhThu, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37)
                .addComponent(btnTonKho)
                .addGap(39, 39, 39)
                .addComponent(btnSanPham)
                .addGap(38, 38, 38)
                .addComponent(btnKhachHang)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel4Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btnDoanhThu, btnKhachHang, btnSanPham, btnTonKho});

        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTonKho)
                    .addComponent(btnSanPham)
                    .addComponent(btnKhachHang)
                    .addComponent(btnDoanhThu, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        jPanel4Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {btnDoanhThu, btnKhachHang, btnSanPham, btnTonKho});

        pnlContainer.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "BẢNG THỐNG KÊ", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N
        pnlContainer.setLayout(new java.awt.CardLayout());

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setText("Doanh thu");

        cboThongKe.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Doanh thu theo ngày", "Doanh thu theo tháng", "Doanh thu theo năm" }));
        cboThongKe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboThongKeActionPerformed(evt);
            }
        });

        btnLocDT.setText("Lọc");
        btnLocDT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLocDTActionPerformed(evt);
            }
        });

        jLabel3.setText("Từ ngày");

        jLabel4.setText("Đến ngày");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(cboThongKe, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 311, Short.MAX_VALUE)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spnTuNgayDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spnDenNgayDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnLocDT)
                .addGap(15, 15, 15))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2)
                        .addComponent(cboThongKe, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnLocDT)
                        .addComponent(jLabel3)
                        .addComponent(jLabel4)
                        .addComponent(spnTuNgayDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(spnDenNgayDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tblDoanhThu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Ngày tạo", "Số đơn", "Sản phẩm bán ra", "Doanh thu"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDoanhThu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDoanhThuMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                tblDoanhThuMouseEntered(evt);
            }
        });
        jScrollPane1.setViewportView(tblDoanhThu);

        javax.swing.GroupLayout pnlDoanhThuLayout = new javax.swing.GroupLayout(pnlDoanhThu);
        pnlDoanhThu.setLayout(pnlDoanhThuLayout);
        pnlDoanhThuLayout.setHorizontalGroup(
            pnlDoanhThuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jScrollPane1)
        );
        pnlDoanhThuLayout.setVerticalGroup(
            pnlDoanhThuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDoanhThuLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 331, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(7, Short.MAX_VALUE))
        );

        pnlContainer.add(pnlDoanhThu, "card2");

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel5.setPreferredSize(new java.awt.Dimension(969, 48));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setText("TỒN KHO");

        cboThongKeTonKho.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        cboThongKeTonKho.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Còn hàng", "Hết hàng" }));
        cboThongKeTonKho.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboThongKeTonKhoActionPerformed(evt);
            }
        });

        btnLocTon.setText("LỌC");
        btnLocTon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLocTonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addGap(31, 31, 31)
                .addComponent(cboThongKeTonKho, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addComponent(btnLocTon)
                .addContainerGap(463, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cboThongKeTonKho, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLocTon))
                .addGap(12, 12, 12))
        );

        tblTonKho.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mã sản phẩm", "Tên sản phẩm ", "Màu sắc", "Size", "Xuất xứ", "Số lượng"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblTonKho);

        javax.swing.GroupLayout pnlTonKhoLayout = new javax.swing.GroupLayout(pnlTonKho);
        pnlTonKho.setLayout(pnlTonKhoLayout);
        pnlTonKhoLayout.setHorizontalGroup(
            pnlTonKhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTonKhoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTonKhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane2)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlTonKhoLayout.setVerticalGroup(
            pnlTonKhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTonKhoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlContainer.add(pnlTonKho, "card3");

        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel6.setPreferredSize(new java.awt.Dimension(969, 48));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setText("Sản phẩm bán chạy");

        cboThongKeSPBanChay.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboThongKeSPBanChay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ngày ", "Tháng", "Năm", " " }));
        cboThongKeSPBanChay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboThongKeSPBanChayActionPerformed(evt);
            }
        });

        btnLocSpBanChay.setText("LỌC");
        btnLocSpBanChay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLocSpBanChayActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(cboThongKeSPBanChay, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43)
                .addComponent(spnTuNgaySP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(spnDenNgaySP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(41, 41, 41)
                .addComponent(btnLocSpBanChay)
                .addContainerGap(224, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cboThongKeSPBanChay, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnTuNgaySP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnDenNgaySP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLocSpBanChay))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tblSanPhamBanChay.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Mã sản phẩm", "Tên sản phẩm", "Số lượng bán", "Doanh thu"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblSanPhamBanChay);

        javax.swing.GroupLayout pnlSPBanChayLayout = new javax.swing.GroupLayout(pnlSPBanChay);
        pnlSPBanChay.setLayout(pnlSPBanChayLayout);
        pnlSPBanChayLayout.setHorizontalGroup(
            pnlSPBanChayLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSPBanChayLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSPBanChayLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane3))
                .addContainerGap())
        );
        pnlSPBanChayLayout.setVerticalGroup(
            pnlSPBanChayLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSPBanChayLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlContainer.add(pnlSPBanChay, "card4");

        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel7.setPreferredSize(new java.awt.Dimension(969, 48));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setText("Khách hàng mua nhiều");

        cboKhachHang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboKhachHang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ngày", "Tháng", "Năm" }));
        cboKhachHang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboKhachHangActionPerformed(evt);
            }
        });

        btnLocKhMuaNhieu.setText("LỌC");
        btnLocKhMuaNhieu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLocKhMuaNhieuActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addComponent(cboKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, 334, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(75, 75, 75)
                .addComponent(spnTuNgayKH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(spnDenNgayKH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(41, 41, 41)
                .addComponent(btnLocKhMuaNhieu)
                .addContainerGap(98, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(spnTuNgayKH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(spnDenNgayKH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnLocKhMuaNhieu))
                    .addComponent(cboKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addContainerGap())
        );

        tblKhachHangMuaNhieu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã khách hàng", "Tên khách hàng", "Số điện thoại", "Số lần mua", "Tổng tiền đã mua"
            }
        ));
        jScrollPane4.setViewportView(tblKhachHangMuaNhieu);

        javax.swing.GroupLayout pnlKhMuaNhieuLayout = new javax.swing.GroupLayout(pnlKhMuaNhieu);
        pnlKhMuaNhieu.setLayout(pnlKhMuaNhieuLayout);
        pnlKhMuaNhieuLayout.setHorizontalGroup(
            pnlKhMuaNhieuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKhMuaNhieuLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlKhMuaNhieuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane4))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlKhMuaNhieuLayout.setVerticalGroup(
            pnlKhMuaNhieuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKhMuaNhieuLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlContainer.add(pnlKhMuaNhieu, "card5");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(pnlContainer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlContainer, javax.swing.GroupLayout.PREFERRED_SIZE, 421, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(276, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboThongKeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboThongKeActionPerformed
        int selectedIndex = cboThongKe.getSelectedIndex();
        Date today = new Date();
        Date startDate = null;
        Date endDate = today;

        switch (selectedIndex) {
            case 0: // Doanh thu theo ngày
                startDate = today;
                break;
            case 1: // Doanh thu theo tháng
                startDate = XDate.getFirstDayOfMonth(today);
                break;
            case 2: // Doanh thu theo năm
                startDate = XDate.getFirstDayOfYear(today);
                break;
            default:
                return;
        }

        if (startDate != null) {
            spnTuNgayDT.setValue(startDate);
            spnDenNgayDT.setValue(endDate);
        }
    }//GEN-LAST:event_cboThongKeActionPerformed

    private void btnLocDTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLocDTActionPerformed

        Date tuNgay = (Date) spnTuNgayDT.getValue();
        Date denNgay = (Date) spnDenNgayDT.getValue();

        if (tuNgay == null || denNgay == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đủ TỪ NGÀY và ĐẾN NGÀY!");
            return;
        }
        if (tuNgay.after(denNgay)) {
            JOptionPane.showMessageDialog(this, "Từ ngày không được lớn hơn Đến ngày!");
            return;
        }

        List<ThongKe> list = thongKeDao.getThongKeDoanhThu(tuNgay, denNgay);
        fillTableDoanhThu(list);
    }//GEN-LAST:event_btnLocDTActionPerformed

    private void cboThongKeTonKhoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboThongKeTonKhoActionPerformed
        // TODO add your handling code here:


    }//GEN-LAST:event_cboThongKeTonKhoActionPerformed

    private void btnTonKhoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTonKhoActionPerformed
        CardLayout cardLayout = (CardLayout) pnlContainer.getLayout();
        cardLayout.show(pnlContainer, "pnlTonKho");
        clearTable(tblTonKho);
        int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xem thống kê tồn kho không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            loadTonKho();
        }

    }//GEN-LAST:event_btnTonKhoActionPerformed

    private void btnDoanhThuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDoanhThuActionPerformed
        CardLayout cardLayout = (CardLayout) pnlContainer.getLayout();
        cardLayout.show(pnlContainer, "pnlDoanhThu");
        clearTable(tblDoanhThu);
        int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xem thống kê doanh thu không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            loadDoanhThu();
        }

    }//GEN-LAST:event_btnDoanhThuActionPerformed

    private void btnSanPhamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSanPhamActionPerformed
        CardLayout cardLayout = (CardLayout) pnlContainer.getLayout();
        cardLayout.show(pnlContainer, "pnlSPBanChay");
        clearTable(tblSanPhamBanChay);
        int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xem thống kê sản phẩm bán chạy không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            loadSanPhamBanChay();
        }

    }//GEN-LAST:event_btnSanPhamActionPerformed

    private void btnKhachHangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKhachHangActionPerformed
        CardLayout cardLayout = (CardLayout) pnlContainer.getLayout();
        cardLayout.show(pnlContainer, "pnlKhMuaNhieu");
        clearTable(tblKhachHangMuaNhieu);
        int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xem thống kê khách hàng mua nhiều không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            loadKhachHangMuaNhieu();
        }

    }//GEN-LAST:event_btnKhachHangActionPerformed

    private void btnLocTonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLocTonActionPerformed
        String selectedOption = (String) cboThongKeTonKho.getSelectedItem();

        if (selectedOption == null || selectedOption.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn mục thống kê tồn kho!");
            return;
        }

        JOptionPane.showMessageDialog(this, "Đang lọc tồn kho theo: " + selectedOption);

        List<ThongKe> list;
        switch (selectedOption) {
            case "Còn hàng":
                list = thongKeDao.getThongKeTonKhoConHang();
                break;
            case "Hết hàng":
                list = thongKeDao.getThongKeTonKhoHetHang();
                break;
            default:
                list = thongKeDao.getThongKeTonKho();
                break;
        }
        fillTableTonKho(list);
    }//GEN-LAST:event_btnLocTonActionPerformed

    private void btnLocSpBanChayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLocSpBanChayActionPerformed
        Date tuNgay = (Date) spnTuNgaySP.getValue();
        Date denNgay = (Date) spnDenNgaySP.getValue();

        List<ThongKe> list = thongKeDao.getSanPhamBanChay(tuNgay, denNgay);
        fillTableBanChay(list);
    }//GEN-LAST:event_btnLocSpBanChayActionPerformed

    private void btnLocKhMuaNhieuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLocKhMuaNhieuActionPerformed
        Date tuNgay = (Date) spnTuNgayKH.getValue();
        Date denNgay = (Date) spnDenNgayKH.getValue();

        List<ThongKe> list = thongKeDao.getKhachHangMuaNhieu(tuNgay, denNgay);
        fillTableKhachHang(list);
    }//GEN-LAST:event_btnLocKhMuaNhieuActionPerformed

    private void cboThongKeSPBanChayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboThongKeSPBanChayActionPerformed
        // TODO add your handling code here:
        int selectedIndex = cboThongKeSPBanChay.getSelectedIndex();
        Date today = new Date();
        Date startDate = null;
        Date endDate = today;

        switch (selectedIndex) {
            case 0: // Theo ngày
                startDate = today;
                break;
            case 1: // Theo tháng
                startDate = XDate.getFirstDayOfMonth(today);
                break;
            case 2: // Theo năm
                startDate = XDate.getFirstDayOfYear(today);
                break;
            default:
                return;
        }

        if (startDate != null) {
            spnTuNgaySP.setValue(startDate);
            spnDenNgaySP.setValue(endDate);
        }
    }//GEN-LAST:event_cboThongKeSPBanChayActionPerformed

    private void cboKhachHangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboKhachHangActionPerformed
        // TODO add your handling code here:
        int selectedIndex = cboKhachHang.getSelectedIndex();
        Date today = new Date();
        Date startDate = null;
        Date endDate = today;

        switch (selectedIndex) {
            case 0: // Theo ngày
                startDate = today;
                break;
            case 1: // Theo tháng
                startDate = XDate.getFirstDayOfMonth(today);
                break;
            case 2: // Theo năm
                startDate = XDate.getFirstDayOfYear(today);
                break;
            default:
                return;
        }

        if (startDate != null) {
            spnTuNgayKH.setValue(startDate);
            spnDenNgayKH.setValue(endDate);
        }
    }//GEN-LAST:event_cboKhachHangActionPerformed

    private void tblDoanhThuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDoanhThuMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tblDoanhThuMouseClicked

    private void tblDoanhThuMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDoanhThuMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_tblDoanhThuMouseEntered


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton btnDoanhThu;
    private javax.swing.JToggleButton btnKhachHang;
    private javax.swing.JToggleButton btnLocDT;
    private javax.swing.JToggleButton btnLocKhMuaNhieu;
    private javax.swing.JToggleButton btnLocSpBanChay;
    private javax.swing.JButton btnLocTon;
    private javax.swing.JToggleButton btnSanPham;
    private javax.swing.JToggleButton btnTonKho;
    private javax.swing.JComboBox<String> cboKhachHang;
    private javax.swing.JComboBox<String> cboThongKe;
    private javax.swing.JComboBox<String> cboThongKeSPBanChay;
    private javax.swing.JComboBox<String> cboThongKeTonKho;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JPanel pnlContainer;
    private javax.swing.JPanel pnlDoanhThu;
    private javax.swing.JPanel pnlKhMuaNhieu;
    private javax.swing.JPanel pnlSPBanChay;
    private javax.swing.JPanel pnlTonKho;
    private javax.swing.JSpinner spnDenNgayDT;
    private javax.swing.JSpinner spnDenNgayKH;
    private javax.swing.JSpinner spnDenNgaySP;
    private javax.swing.JSpinner spnTuNgayDT;
    private javax.swing.JSpinner spnTuNgayKH;
    private javax.swing.JSpinner spnTuNgaySP;
    private javax.swing.JTable tblDoanhThu;
    private javax.swing.JTable tblKhachHangMuaNhieu;
    private javax.swing.JTable tblSanPhamBanChay;
    private javax.swing.JTable tblTonKho;
    // End of variables declaration//GEN-END:variables
}
