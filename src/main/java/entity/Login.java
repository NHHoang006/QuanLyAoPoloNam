package entity;

import lombok.*;

/**
 *
 * @author Admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Login {

    private String TaiKhoan;
    private String MatKhau;
    private String MaNhanVien;
    private String MaChucVu;   // Mã chức vụ (VD: QL, NV)
    private String TenChucVu;  // Tên quyền (VD: Quản lý, Nhân viên)
    private Boolean TrangThai;
    private String TenNhanVien; // TenNV
}
