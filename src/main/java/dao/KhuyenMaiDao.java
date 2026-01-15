/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import entity.KhuyenMai;
import java.util.List;
import uitl.XJdbc;
import uitl.XQuery;

/**
 *
 * @author Lenovo
 */
public class KhuyenMaiDao {
String selectAllSql = """
        SELECT 
            maPhieu,
            tenPhieu,
            tenHinhThucGG,
            giaTri,
            soLuong,
            ngayBatDau,
            ngayKetThuc,
            dieuKienApDung,
            trangThai
        FROM PhieuGiamGia
    """;

    String selectByIdSql = """
        SELECT 
            maPhieu,
            tenPhieu,
            tenHinhThucGG,
            giaTri,
            soLuong,
            ngayBatDau,
            ngayKetThuc,
            dieuKienApDung,
            trangThai
        FROM PhieuGiamGia
        WHERE maPhieu = ?
    """;

    String selectActiveSql = """
        SELECT 
            maPhieu,
            tenPhieu,
            tenHinhThucGG,
            giaTri,
            soLuong,
            ngayBatDau,
            ngayKetThuc,
            dieuKienApDung,
            trangThai
        FROM PhieuGiamGia
        WHERE trangThai = 1
    """;
    
    public KhuyenMai findById(String maPhieu) {
        List<KhuyenMai> list = XQuery.getBeanList(KhuyenMai.class, selectByIdSql, maPhieu);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<KhuyenMai> getAll() {
        return XQuery.getBeanList(KhuyenMai.class, selectAllSql);
    }

    public List<KhuyenMai> getAllActive() {
        return XQuery.getBeanList(KhuyenMai.class, selectActiveSql);
    }
    
    
}
