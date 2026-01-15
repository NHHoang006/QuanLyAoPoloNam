/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entity;

import java.math.BigDecimal;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ThongKe {
    /* ====== Doanh thu ====== */
    private Date NgayTao;              // Ngày tạo đơn (nếu theo ngày)
    private Integer Nam;               // Năm
    private Integer Thang;             // Tháng
    private Integer Tuan;              // Tuần

    private Integer SoDon;             // Số đơn hàng
    private Integer SanPhamBanRa;      // Số sản phẩm bán ra
    private BigDecimal GiamGia;        // Tổng giảm giá
    private BigDecimal SauGiam;        // Doanh thu sau giảm
    private BigDecimal DoanhThu;       // Doanh thu trước giảm hoặc tổng thu

    /* ====== Tồn kho ====== */
    private String MaSanPham;          // Mã sản phẩm
    private String TenSanPham;         // Tên sản phẩm
    private String MauSac;             // Màu sắc
    private String Size;               // Size
    private String XuatXu;             // Xuất xứ
    private Integer SoLuong;           // Số lượng tồn

    /* ====== Khách hàng mua nhiều ====== */
    private String MaKhachHang;        // Mã khách hàng
    private String TenKhachHang;       // Tên khách hàng
    private String SoDienThoai;        // SĐT khách hàng
    private Integer SoLanMua;          // Số lần mua
    private BigDecimal TongTienDaMua;  // Tổng tiền đã mua

    /* ====== Sản phẩm bán chạy ====== */
    private Integer SoLuongBan;        // Số lượng bán
    private BigDecimal DoanhThuSanPham; // Doanh thu của sản phẩm
}
