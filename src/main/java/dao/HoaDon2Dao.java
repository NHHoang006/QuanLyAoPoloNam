package dao;

//import entity.HoaDon;
import entity.HoaDon2;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import uitl.XQuery;
import java.util.Date;
import uitl.XJdbc;

/**
 *
 * @author Admin
 */
public class HoaDon2Dao {
String getAllSql = """
                       SELECT 
                       kh.MaKhachHang,
                       kh.TenKhachHang,
                       kh.SoDienThoai,
                       hd.MaHoaDon,
                       hd.TongTien,
                       hd.giaTri,
                       hd.TienSauGiam,
                       hd.TrangThai,
                       nv.MaNhanVien,
                       nv.hoTen,
                       hd.NgayTao
                       FROM HoaDon hd
                       INNER JOIN NhanVien nv ON nv.MaNhanVien = hd.MaNhanVien
                       INNER JOIN KhachHang kh ON kh.MaKhachHang = hd.MaKhachHang;
                       """;
    
    String findNgayTaoKhoangSql = """
                       SELECT 
                       kh.MaKhachHang,
                       kh.TenKhachHang,
                       kh.SoDienThoai,
                       hd.MaHoaDon,
                       hd.TongTien,
                       hd.giaTri,
                       hd.TienSauGiam,
                       hd.TrangThai,
                       nv.MaNhanVien,
                       nv.hoTen,
                       hd.NgayTao
                       FROM HoaDon hd
                       INNER JOIN NhanVien nv ON nv.MaNhanVien = hd.MaNhanVien
                       INNER JOIN KhachHang kh ON kh.MaKhachHang = hd.MaKhachHang
                       WHERE hd.NgayTao BETWEEN ? AND ?
                       """;
    
    public List<HoaDon2> getAll() {
        return XQuery.getBeanList(HoaDon2.class, getAllSql);
    }
    
    public List<HoaDon2> findByNgay(java.sql.Date date) {
        String sql = """
                       SELECT 
                       kh.MaKhachHang,
                       kh.TenKhachHang,
                       kh.SoDienThoai,
                       hd.MaHoaDon,
                       hd.TongTien,
                       hd.giaTri,
                       hd.TienSauGiam,
                       hd.TrangThai,
                       nv.MaNhanVien,
                       nv.hoTen,
                       hd.NgayTao
                       FROM HoaDon hd
                       INNER JOIN NhanVien nv ON nv.MaNhanVien = hd.MaNhanVien
                       INNER JOIN KhachHang kh ON kh.MaKhachHang = hd.MaKhachHang
                       WHERE CAST(hd.NgayTao AS DATE) = ?
                     """;
        return XQuery.getBeanList(HoaDon2.class, sql, date);
    }
    

    public List<HoaDon2> findAllFields(String keyword) {
        String findAllsql = """
                        SELECT 
                        kh.MaKhachHang,
                        kh.TenKhachHang,
                        kh.SoDienThoai,
                        hd.MaHoaDon,
                        hd.TongTien,
                        hd.giaTri,
                        hd.TienSauGiam,
                        hd.TrangThai,
                        nv.MaNhanVien,
                        nv.hoTen,
                        hd.NgayTao
                        FROM HoaDon hd
                        INNER JOIN NhanVien nv ON nv.MaNhanVien = hd.MaNhanVien
                        INNER JOIN KhachHang kh ON kh.MaKhachHang = hd.MaKhachHang
                        WHERE kh.TenKhachHang LIKE ? OR kh.SoDienThoai LIKE ? OR hd.MaHoaDon LIKE ?
                        """;
        String searchKeyword = "%" + keyword + "%";
        return XQuery.getBeanList(HoaDon2.class, findAllsql, searchKeyword, searchKeyword, searchKeyword);
    }

    public List<HoaDon2> findNgayTaoKhoang(Date startDate, Date endDate) {
        return XQuery.getBeanList(HoaDon2.class, findNgayTaoKhoangSql, startDate, endDate);
    }

    public List<HoaDon2> selectByFilter(String boLoc) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
        // Phương thức mới được thêm vào để tìm kiếm theo trạng thái
    public List<HoaDon2> findTrangThai(boolean trangThai) {
        String sql = """
                       SELECT 
                       kh.MaKhachHang,
                       kh.TenKhachHang,
                       kh.SoDienThoai,
                       hd.MaHoaDon,
                       hd.TongTien,
                       hd.giaTri,
                       hd.TienSauGiam,
                       hd.TrangThai,
                       nv.MaNhanVien,
                       nv.hoTen,
                       hd.NgayTao
                       FROM HoaDon hd
                       INNER JOIN NhanVien nv ON nv.MaNhanVien = hd.MaNhanVien
                       INNER JOIN KhachHang kh ON kh.MaKhachHang = hd.MaKhachHang
                       WHERE hd.TrangThai = ?
                     """;
        return XQuery.getBeanList(HoaDon2.class, sql, trangThai);
    }

    public List<HoaDon2> selectByFilter(int thang) {
        List<HoaDon2> list = new ArrayList<>();
        try {
            String sql = """
            SELECT 
                hd.MaHoaDon,
                hd.NgayTao,
                hd.MaNhanVien,
                kh.TenKhachHang,
                hd.TongTien
            FROM HoaDon hd
            INNER JOIN KhachHang kh ON kh.MaKhachHang = hd.MaKhachHang
            WHERE MONTH(hd.NgayTao) = ?
        """;
            ResultSet rs = XJdbc.query(sql, thang);
            while (rs.next()) {
                HoaDon2 hd = new HoaDon2();
                hd.setMaHoaDon(rs.getString("MaHoaDon"));
                hd.setNgayTao(rs.getDate("NgayTao"));
                hd.setMaNhanVien(rs.getString("MaNhanVien"));
                hd.setTenKhachHang(rs.getString("TenKhachHang"));
                hd.setTongTien(BigDecimal.ONE);
                list.add(hd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
