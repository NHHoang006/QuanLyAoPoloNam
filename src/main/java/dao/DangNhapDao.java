/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import entity.Login;
import entity.NhanVien;
import entity.NhanVien;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import uitl.XJdbc;

/**
 *
 * @author Lenovo
 */
public class DangNhapDao {

    public Login selectById(String taiKhoan) {
        String sql = "SELECT dn.TaiKhoan, dn.MatKhau, dn.MaNhanVien, dn.MaChucVu, cv.TenChucVu, dn.TrangThai "
                + "FROM DangNhap dn "
                + "JOIN ChucVu cv ON dn.MaChucVu = cv.MaChucVu "
                + "WHERE dn.TaiKhoan = ?";
        List<Login> list = XJdbc.getBeanList(Login.class, sql, taiKhoan);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean checkLogin(String user, String pass) {
        String sql = "SELECT * FROM DangNhap WHERE TaiKhoan = ? AND MatKhau = ?";
        List<Login> list = selectBySql(sql, user, pass);
        return !list.isEmpty();
    }

    public List<Login> selectAll() {
        String sql = "SELECT * FROM DangNhap";
        return selectBySql(sql);
    }

    protected List<Login> selectBySql(String sql, Object... args) {
        List<Login> list = new ArrayList<>();
        try {
            ResultSet rs = XJdbc.query(sql, args);
            while (rs.next()) {
                Login entity = new Login();
                entity.setTaiKhoan(rs.getString("TaiKhoan"));
                entity.setMatKhau(rs.getString("MatKhau"));
                entity.setMaNhanVien(rs.getString("MaNhanVien"));
                entity.setMaChucVu(rs.getString("MaChucVu"));
                entity.setTrangThai(rs.getBoolean("TrangThai"));
                list.add(entity);
            }
            rs.getStatement().getConnection().close();
            return list;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
