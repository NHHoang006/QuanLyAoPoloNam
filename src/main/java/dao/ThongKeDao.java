/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import entity.ThongKe;
import java.util.Date;
import java.util.List;
import uitl.XJdbc;
import uitl.XQuery;

/**
 *
 * @author hp
 */
public class ThongKeDao {
// ------------------ DOANH THU ------------------

    // wrapper (ghi nhớ: có thể gọi trực tiếp getDoanhThuTheoNgay)
    public List<ThongKe> getThongKeDoanhThu(Date tuNgay, Date denNgay) {
        return getDoanhThuTheoNgay(tuNgay, denNgay);
    }

    // Theo ngày
    public List<ThongKe> getDoanhThuTheoNgay(Date tuNgay, Date denNgay) {
        String sql = """
            SELECT 
                hd.NgayTao AS NgayTao,
                COUNT(DISTINCT hd.MaHoaDon) AS SoDon,
                SUM(cthd.SoLuong) AS SanPhamBanRa,
                SUM(ISNULL(hd.giaTri,0)) AS GiamGia,
                SUM(ISNULL(hd.TienSauGiam,0)) AS SauGiam,
                SUM(ISNULL(hd.TongTien,0)) AS DoanhThu
            FROM HoaDon hd
            JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon
            WHERE hd.NgayTao BETWEEN ? AND ?
            GROUP BY hd.NgayTao
            ORDER BY hd.NgayTao
        """;
        return XJdbc.getBeanList(ThongKe.class, sql,
                new java.sql.Date(tuNgay.getTime()),
                new java.sql.Date(denNgay.getTime()));
    }

    // Theo tháng
    public List<ThongKe> getDoanhThuTheoThang(Date tuNgay, Date denNgay) {
        String sql = """
            SELECT 
                YEAR(hd.NgayTao) AS Nam,
                MONTH(hd.NgayTao) AS Thang,
                COUNT(DISTINCT hd.MaHoaDon) AS SoDon,
                SUM(cthd.SoLuong) AS SanPhamBanRa,
                SUM(ISNULL(hd.giaTri,0)) AS GiamGia,
                SUM(ISNULL(hd.TienSauGiam,0)) AS SauGiam,
                SUM(ISNULL(hd.TongTien,0)) AS DoanhThu
            FROM HoaDon hd
            JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon
            WHERE hd.NgayTao BETWEEN ? AND ?
            GROUP BY YEAR(hd.NgayTao), MONTH(hd.NgayTao)
            ORDER BY Nam, Thang
        """;
        return XJdbc.getBeanList(ThongKe.class, sql,
                new java.sql.Date(tuNgay.getTime()),
                new java.sql.Date(denNgay.getTime()));
    }

    // Theo năm
    public List<ThongKe> getDoanhThuTheoNam(Date tuNgay, Date denNgay) {
        String sql = """
            SELECT 
                YEAR(hd.NgayTao) AS Nam,
                COUNT(DISTINCT hd.MaHoaDon) AS SoDon,
                SUM(cthd.SoLuong) AS SanPhamBanRa,
                SUM(ISNULL(hd.giaTri,0)) AS GiamGia,
                SUM(ISNULL(hd.TienSauGiam,0)) AS SauGiam,
                SUM(ISNULL(hd.TongTien,0)) AS DoanhThu
            FROM HoaDon hd
            JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon
            WHERE hd.NgayTao BETWEEN ? AND ?
            GROUP BY YEAR(hd.NgayTao)
            ORDER BY Nam
        """;
        return XJdbc.getBeanList(ThongKe.class, sql,
                new java.sql.Date(tuNgay.getTime()),
                new java.sql.Date(denNgay.getTime()));
    }

    // Toàn bộ doanh thu (mặc định khi mở tab)
    public List<ThongKe> getDoanhThuTatCa() {
        String sql = """
            SELECT NgayTao, SoDon, SanPhamBanRa, GiamGia, SauGiam, DoanhThu
            FROM V_ThongKeDoanhThu
            ORDER BY NgayTao
        """;
        return XJdbc.getBeanList(ThongKe.class, sql);
    }

    // ------------------ TON KHO ------------------
    public List<ThongKe> getThongKeTonKho() {
        String sql = """
            SELECT MaSanPham, TenSanPham, MauSac, Size, XuatXu, SoLuong
            FROM V_ThongKeTonKho
            ORDER BY TenSanPham
        """;
        return XJdbc.getBeanList(ThongKe.class, sql);
    }

    public List<ThongKe> getThongKeTonKhoConHang() {
        String sql = """
            SELECT MaSanPham, TenSanPham, MauSac, Size, XuatXu, SoLuong
            FROM V_ThongKeTonKho
            WHERE SoLuong > 0
            ORDER BY TenSanPham
        """;
        return XJdbc.getBeanList(ThongKe.class, sql);
    }

    public List<ThongKe> getThongKeTonKhoHetHang() {
        String sql = """
            SELECT MaSanPham, TenSanPham, MauSac, Size, XuatXu, SoLuong
            FROM V_ThongKeTonKho
            WHERE SoLuong = 0
            ORDER BY TenSanPham
        """;
        return XJdbc.getBeanList(ThongKe.class, sql);
    }

    // ------------------ SAN PHAM BAN CHAY ------------------
    // Theo khoảng ngày (mặc định sắp theo số lượng)
    public List<ThongKe> getSanPhamBanChay(Date tuNgay, Date denNgay) {
        String sql = """
            SELECT 
                sp.MaSanPham AS MaSanPham,
                sp.TenSanPham AS TenSanPham,
                SUM(cthd.SoLuong) AS SoLuongBan,
                SUM(cthd.SoLuong * cthd.DonGia) AS DoanhThuSanPham
            FROM HoaDon hd
            JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon
            JOIN ChiTietSanPham ctsp ON cthd.MaChiTietSP = ctsp.MaChiTietSP
            JOIN SanPham sp ON ctsp.MaSanPham = sp.MaSanPham
            WHERE hd.NgayTao BETWEEN ? AND ?
            GROUP BY sp.MaSanPham, sp.TenSanPham
            ORDER BY SoLuongBan DESC, DoanhThuSanPham DESC
        """;
        return XJdbc.getBeanList(ThongKe.class, sql,
                new java.sql.Date(tuNgay.getTime()),
                new java.sql.Date(denNgay.getTime()));
    }

    // Theo khoảng ngày + sortBy ("Số lượng" hoặc "Doanh thu")
    public List<ThongKe> getSanPhamBanChay(Date tuNgay, Date denNgay, String sortBy) {
        String order = "SoLuongBan";
        if (sortBy != null && sortBy.trim().toLowerCase().contains("doanh")) {
            order = "DoanhThuSanPham";
        }
        String sql = """
            SELECT 
                sp.MaSanPham AS MaSanPham,
                sp.TenSanPham AS TenSanPham,
                SUM(cthd.SoLuong) AS SoLuongBan,
                SUM(cthd.SoLuong * cthd.DonGia) AS DoanhThuSanPham
            FROM HoaDon hd
            JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon
            JOIN ChiTietSanPham ctsp ON cthd.MaChiTietSP = ctsp.MaChiTietSP
            JOIN SanPham sp ON ctsp.MaSanPham = sp.MaSanPham
            WHERE hd.NgayTao BETWEEN ? AND ?
            GROUP BY sp.MaSanPham, sp.TenSanPham
            ORDER BY """ + order + " DESC";
        return XJdbc.getBeanList(ThongKe.class, sql,
                new java.sql.Date(tuNgay.getTime()),
                new java.sql.Date(denNgay.getTime()));
    }

    // Toàn bộ sản phẩm bán chạy (không theo ngày)
    public List<ThongKe> getSanPhamBanChayTatCa() {
        String sql = """
            SELECT 
                sp.MaSanPham AS MaSanPham,
                sp.TenSanPham AS TenSanPham,
                SUM(cthd.SoLuong) AS SoLuongBan,
                SUM(cthd.SoLuong * cthd.DonGia) AS DoanhThuSanPham
            FROM ChiTietHoaDon cthd
            JOIN ChiTietSanPham ctsp ON cthd.MaChiTietSP = ctsp.MaChiTietSP
            JOIN SanPham sp ON ctsp.MaSanPham = sp.MaSanPham
            GROUP BY sp.MaSanPham, sp.TenSanPham
            ORDER BY SoLuongBan DESC, DoanhThuSanPham DESC
        """;
        return XJdbc.getBeanList(ThongKe.class, sql);
    }

    // ------------------ KHACH HANG MUA NHIEU ------------------
    // Theo khoảng ngày + sortBy ("So lan mua" hoặc "Tong tien")
    public List<ThongKe> getKhachHangMuaNhieu(Date tuNgay, Date denNgay, String sortBy) {
        String order = "SoLanMua";
        if (sortBy != null && sortBy.trim().toLowerCase().contains("tong")) {
            order = "TongTienDaMua";
        }
        String sql = """
        SELECT
            kh.MaKhachHang AS MaKhachHang,
            kh.TenKhachHang AS TenKhachHang,
            kh.SoDienThoai AS SoDienThoai,
            COUNT(DISTINCT hd.MaHoaDon) AS SoLanMua,
            SUM(ISNULL(hd.TienSauGiam, hd.TongTien)) AS TongTienDaMua
        FROM HoaDon hd
        JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang
        JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon
        WHERE hd.NgayTao BETWEEN ? AND ?
        GROUP BY kh.MaKhachHang, kh.TenKhachHang, kh.SoDienThoai
        ORDER BY """ + order + " DESC"; // Đã thêm khoảng trắng
        return XJdbc.getBeanList(ThongKe.class, sql,
                new java.sql.Date(tuNgay.getTime()),
                new java.sql.Date(denNgay.getTime()));
    }

    // Theo khoảng ngày (mặc định sắp theo tổng tiền)
    public List<ThongKe> getKhachHangMuaNhieu(Date tuNgay, Date denNgay) {
        String sql = """
            SELECT 
                kh.MaKhachHang AS MaKhachHang,
                kh.TenKhachHang AS TenKhachHang,
                kh.SoDienThoai AS SoDienThoai,
                COUNT(DISTINCT hd.MaHoaDon) AS SoLanMua,
                SUM(ISNULL(hd.TienSauGiam, hd.TongTien)) AS TongTienDaMua
            FROM HoaDon hd
            JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang
            JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon
            WHERE hd.NgayTao BETWEEN ? AND ?
            GROUP BY kh.MaKhachHang, kh.TenKhachHang, kh.SoDienThoai
            ORDER BY TongTienDaMua DESC
        """;
        return XJdbc.getBeanList(ThongKe.class, sql,
                new java.sql.Date(tuNgay.getTime()),
                new java.sql.Date(denNgay.getTime()));
    }

    // Toàn bộ KH mua nhiều (không theo ngày)
    public List<ThongKe> getKhachHangMuaNhieuTatCa() {
        String sql = """
            SELECT 
                kh.MaKhachHang AS MaKhachHang,
                kh.TenKhachHang AS TenKhachHang,
                kh.SoDienThoai AS SoDienThoai,
                COUNT(DISTINCT hd.MaHoaDon) AS SoLanMua,
                SUM(ISNULL(hd.TienSauGiam, hd.TongTien)) AS TongTienDaMua
            FROM HoaDon hd
            JOIN KhachHang kh ON hd.MaKhachHang = kh.MaKhachHang
            JOIN ChiTietHoaDon cthd ON hd.MaHoaDon = cthd.MaHoaDon
            GROUP BY kh.MaKhachHang, kh.TenKhachHang, kh.SoDienThoai
            ORDER BY TongTienDaMua DESC
        """;
        return XJdbc.getBeanList(ThongKe.class, sql);
    }
}
