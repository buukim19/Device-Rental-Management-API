package com.example.device_apisever.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Hợp đồng thuê thiết bị.
 * NguonTao: 1 = nhân viên tạo thay, 2 = khách hàng tự tạo qua app.
 * Vòng đời trạng thái:
 *   1=Chờ xác nhận → 2=Đã XN-Chờ TT cọc → 3=Chờ nhận TB → 4=Đang cho thuê
 *   → 8=Đã thu hồi TB → 9=Đang kiểm tra → 10=Chờ TT nợ → 12=Hoàn tất
 *   Nhánh hủy: 7=Đã hủy bởi KH, 11=Đã hủy, 6=Quá hạn TT, 5=Vi phạm chấm dứt
 * LoaiHopDong: 1=Cá nhân, 2=Doanh nghiệp, 3=Hỏa tốc
 */
@Entity
@Table(name = "HopDongThue")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HopDongThue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HopDongID")
    private Integer hopDongId;

    @Column(name = "NguoiDungKhachID", nullable = false)
    private Integer nguoiDungKhachId;

    @Column(name = "NguoiDungTaoID", nullable = false)
    private Integer nguoiDungTaoId;

    @Column(name = "NgayLap", nullable = false, updatable = false)
    private LocalDateTime ngayLap;

    @Column(name = "NgayBatDauThue", nullable = false)
    private LocalDateTime ngayBatDauThue;

    @Column(name = "NgayDuKienTra", nullable = false)
    private LocalDateTime ngayDuKienTra;

    @Column(name = "NgayTraThucTe")
    private LocalDateTime ngayTraThucTe;

    @Column(name = "DiaDiemGiao", nullable = false, length = 500)
    private String diaDiemGiao;

    @Column(name = "TienCoc", nullable = false, precision = 18, scale = 2)
    private BigDecimal tienCoc;

    @Column(name = "TongTienThue", nullable = false, precision = 18, scale = 2)
    private BigDecimal tongTienThue;

    @Column(name = "PhiBoiThuong", nullable = false, precision = 18, scale = 2)
    private BigDecimal phiBoiThuong;

    @Column(name = "TrangThaiID", nullable = false)
    private Integer trangThaiId;

    @Column(name = "NguonTao", nullable = false)
    private Integer nguonTao;

    @Column(name = "GhiChu", length = 500)
    private String ghiChu;

    // ── Mở rộng cho thanh toán online & hợp đồng điện tử ──
    @Column(name = "DiaChiGiaoID")
    private Integer diaChiGiaoId;

    @Column(name = "PhuongThucThanhToan")
    private Integer phuongThucThanhToan;

    @Column(name = "ThueVAT", precision = 18, scale = 2)
    private BigDecimal thueVat;

    @Column(name = "PhiTreHanPhanTram", precision = 5, scale = 2)
    private BigDecimal phiTreHanPhanTram;

    @Column(name = "SoNgayTreHanMoiKy")
    private Integer soNgayTreHanMoiKy;

    @Column(name = "SoNgayViPhamChamDut")
    private Integer soNgayViPhamChamDut;

    @Column(name = "PhiVeSinhChuyenSau", precision = 18, scale = 2)
    private BigDecimal phiVeSinhChuyenSau;

    @Column(name = "KhauHaoHaoMonNam", precision = 18, scale = 2)
    private BigDecimal khauHaoHaoMonNam;

    @Column(name = "PhiGianDoanPhanTram", precision = 5, scale = 2)
    private BigDecimal phiGianDoanPhanTram;

    @Column(name = "GhiChuKhachHang", length = 500)
    private String ghiChuKhachHang;

    @Column(name = "NgayKyDienTu")
    private LocalDateTime ngayKyDienTu;

    @Column(name = "MaPinXacNhan", length = 255)
    private String maPinXacNhan;

    // ── Phân loại & Hỏa tốc ──
    @Column(name = "LoaiHopDongID")
    private Integer loaiHopDongId;

    @Column(name = "LaHoaToc", nullable = false)
    private Boolean laHoaToc;

    @Column(name = "PhiHoaToc", precision = 18, scale = 2)
    private BigDecimal phiHoaToc;

    @Column(name = "HanThanhToan")
    private LocalDateTime hanThanhToan;

    @Column(name = "LyDoHuy", length = 500)
    private String lyDoHuy;

    // ── Thanh lý trước hạn ──
    @Column(name = "PhiThanhLyTruocHan", precision = 18, scale = 2)
    private BigDecimal phiThanhLyTruocHan;

    @Column(name = "LyDoThanhLy", length = 500)
    private String lyDoThanhLy;

    @Column(name = "NgayYeuCauThanhLy")
    private LocalDateTime ngayYeuCauThanhLy;

    @Column(name = "LyDoTuChoiThanhLy", length = 500)
    private String lyDoTuChoiThanhLy;

    // ── Gia hạn hợp đồng ──
    @Column(name = "SoThangGiaHan")
    private Integer soThangGiaHan;

    @Column(name = "TienThueGiaHan", precision = 18, scale = 2)
    private BigDecimal tienThueGiaHan;

    @Column(name = "NgayDuKienTraGoc")
    private LocalDateTime ngayDuKienTraGoc;

    @Column(name = "NgayYeuCauGiaHan")
    private LocalDateTime ngayYeuCauGiaHan;

    @Column(name = "LyDoGiaHan", length = 500)
    private String lyDoGiaHan;

    @Column(name = "DaGiaHan", nullable = false)
    private Boolean daGiaHan;

    @Column(name = "LyDoTuChoiGiaHan", length = 500)
    private String lyDoTuChoiGiaHan;

    @PrePersist
    protected void onCreate() {
        if (ngayLap == null) ngayLap = LocalDateTime.now();
        if (daGiaHan == null) daGiaHan = false;
        if (soThangGiaHan == null) soThangGiaHan = 0;
        if (tienThueGiaHan == null) tienThueGiaHan = BigDecimal.ZERO;
        if (tienCoc == null) tienCoc = BigDecimal.ZERO;
        if (tongTienThue == null) tongTienThue = BigDecimal.ZERO;
        if (phiBoiThuong == null) phiBoiThuong = BigDecimal.ZERO;
        if (trangThaiId == null) trangThaiId = 1;
        if (nguonTao == null) nguonTao = 2;
        if (thueVat == null) thueVat = BigDecimal.ZERO;
        if (phiTreHanPhanTram == null) phiTreHanPhanTram = new BigDecimal("3.0");
        if (soNgayTreHanMoiKy == null) soNgayTreHanMoiKy = 3;
        if (soNgayViPhamChamDut == null) soNgayViPhamChamDut = 15;
        if (phiVeSinhChuyenSau == null) phiVeSinhChuyenSau = new BigDecimal("1000000");
        if (phiGianDoanPhanTram == null) phiGianDoanPhanTram = new BigDecimal("50.0");
        if (laHoaToc == null) laHoaToc = false;
        if (phiHoaToc == null) phiHoaToc = BigDecimal.ZERO;
    }
}
