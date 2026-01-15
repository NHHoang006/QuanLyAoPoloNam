package entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 *
 * @author Admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DanhSachSp {
    private String maChiTietSP;
    private String maSanPham;
    private String TenSanPham;
    private BigDecimal gia;
    private String maChatLieu;
    private String maMauSac;
    private String maKichThuoc;
    private int soLuong;
    private String tenMau;
    private String kichThuoc;

    // Các getter & setter tương ứng...
}

