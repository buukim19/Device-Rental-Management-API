package com.example.device_apisever;

import com.example.device_apisever.dto.DuyetGiaHanRequest;
import com.example.device_apisever.dto.GiaHanRequest;
import com.example.device_apisever.dto.GiaHanResponse;
import com.example.device_apisever.dto.ThongBaoRequest;
import com.example.device_apisever.entity.*;
import com.example.device_apisever.exception.BusinessException;
import com.example.device_apisever.repository.*;
import com.example.device_apisever.service.AdminHopDongService;
import com.example.device_apisever.service.HopDongService;
import com.example.device_apisever.service.S3StorageService;
import com.example.device_apisever.service.ThongBaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GiaHanServiceTest {

    @Mock private HopDongThueRepository hopDongRepo;
    @Mock private NguoiDungRepository nguoiDungRepo;
    @Mock private ThietBiRepository thietBiRepo;
    @Mock private LoaiThietBiRepository loaiThietBiRepo;
    @Mock private DiaChiGiaoHangRepository diaChiRepo;
    @Mock private ChiTietThueThietBiRepository chiTietRepo;
    @Mock private GioHangRepository gioHangRepo;
    @Mock private TrangThaiHopDongRepository trangThaiRepo;
    @Mock private ChuKyDienTuRepository chuKyRepo;
    @Mock private ThanhToanRepository thanhToanRepo;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CauHinhHopDongRepository cauHinhRepo;
    @Mock private LoaiHopDongRepository loaiHopDongRepo;
    @Mock private ThongBaoService thongBaoService;
    @Mock private S3StorageService s3StorageService;

    // Repositories for Admin service
    @Mock private LichSuBaoTriRepository lichSuBaoTriRepository;
    @Mock private TinhTrangThietBiRepository tinhTrangThietBiRepository;

    private HopDongService hopDongService;
    private AdminHopDongService adminHopDongService;

    private NguoiDung khach;
    private HopDongThue hopDong;

    @BeforeEach
    void setUp() {
        hopDongService = new HopDongService(
                hopDongRepo, nguoiDungRepo, thietBiRepo, loaiThietBiRepo, diaChiRepo,
                chiTietRepo, gioHangRepo, trangThaiRepo, chuKyRepo, thanhToanRepo,
                passwordEncoder, cauHinhRepo, loaiHopDongRepo, thongBaoService, s3StorageService
        );

        adminHopDongService = new AdminHopDongService(
                hopDongRepo, chiTietRepo, lichSuBaoTriRepository, chuKyRepo,
                thietBiRepo, loaiThietBiRepo, null, nguoiDungRepo,
                trangThaiRepo, tinhTrangThietBiRepository, s3StorageService, thongBaoService
        );

        khach = NguoiDung.builder()
                .nguoiDungId(100)
                .taiKhoan("customer1")
                .hoTen("Nguyen Van A")
                .build();

        hopDong = HopDongThue.builder()
                .hopDongId(1)
                .nguoiDungKhachId(100)
                .trangThaiId(4) // Đang cho thuê
                .ngayLap(LocalDateTime.now().minusDays(10))
                .ngayBatDauThue(LocalDateTime.now().minusDays(10))
                .ngayDuKienTra(LocalDateTime.of(2026, 7, 1, 0, 0)) // 1/7/2026
                .tongTienThue(new BigDecimal("5000000.00"))
                .daGiaHan(false)
                .build();
    }

    @Test
    void testYeuCauGiaHan_Success() {
        // Arrange
        GiaHanRequest req = new GiaHanRequest();
        req.setSoThangGiaHan(3);
        req.setLyDoGiaHan("Du an keo dai");

        when(nguoiDungRepo.findByTaiKhoan("customer1")).thenReturn(Optional.of(khach));
        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        ChiTietThueThietBi ct = ChiTietThueThietBi.builder()
                .hopDongId(1)
                .giaThueThang(new BigDecimal("1000000.00")) // 1,000,000 VND / month
                .build();
        when(chiTietRepo.findByHopDongId(1)).thenReturn(Collections.singletonList(ct));
        when(trangThaiRepo.findById(15)).thenReturn(Optional.of(new TrangThaiHopDong(15, "Chờ duyệt gia hạn")));

        // Act
        GiaHanResponse res = hopDongService.yeuCauGiaHan("customer1", 1, req);

        // Assert
        assertNotNull(res);
        assertEquals(15, hopDong.getTrangThaiId());
        assertEquals(3, hopDong.getSoThangGiaHan());
        assertEquals(new BigDecimal("3000000.00"), hopDong.getTienThueGiaHan());
        assertEquals(LocalDateTime.of(2026, 7, 1, 0, 0), hopDong.getNgayDuKienTraGoc());
        assertEquals("Du an keo dai", hopDong.getLyDoGiaHan());
        assertNull(hopDong.getLyDoTuChoiGiaHan());
        assertNotNull(hopDong.getNgayYeuCauGiaHan());

        // Expected Tra Moi = 1/7/2026 + 3 months = 1/10/2026
        assertEquals(LocalDateTime.of(2026, 10, 1, 0, 0), res.getNgayDuKienTraMoi());

        // Verify admin notification
        verify(thongBaoService).taoThongBao(any(ThongBaoRequest.class), eq(100));
    }

    @Test
    void testYeuCauGiaHan_AlreadyExtended() {
        // Arrange
        hopDong.setDaGiaHan(true);
        GiaHanRequest req = new GiaHanRequest();
        req.setSoThangGiaHan(3);

        when(nguoiDungRepo.findByTaiKhoan("customer1")).thenReturn(Optional.of(khach));
        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            hopDongService.yeuCauGiaHan("customer1", 1, req)
        );
        assertEquals("Hợp đồng này đã được gia hạn. Chỉ được gia hạn 1 lần.", ex.getMessage());
    }

    @Test
    void testYeuCauGiaHan_WrongState() {
        // Arrange
        hopDong.setTrangThaiId(3); // Chờ nhận
        GiaHanRequest req = new GiaHanRequest();
        req.setSoThangGiaHan(3);

        when(nguoiDungRepo.findByTaiKhoan("customer1")).thenReturn(Optional.of(khach));
        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () ->
            hopDongService.yeuCauGiaHan("customer1", 1, req)
        );
        assertEquals("Chỉ có thể gia hạn khi hợp đồng đang cho thuê", ex.getMessage());
    }

    @Test
    void testHuyYeuCauGiaHan_Success() {
        // Arrange
        hopDong.setTrangThaiId(15);
        hopDong.setSoThangGiaHan(3);
        hopDong.setTienThueGiaHan(new BigDecimal("3000000"));
        hopDong.setNgayDuKienTraGoc(LocalDateTime.of(2026, 7, 1, 0, 0));
        hopDong.setNgayYeuCauGiaHan(LocalDateTime.now());
        hopDong.setLyDoGiaHan("Lý do");

        when(nguoiDungRepo.findByTaiKhoan("customer1")).thenReturn(Optional.of(khach));
        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act
        hopDongService.huyYeuCauGiaHan("customer1", 1);

        // Assert
        assertEquals(4, hopDong.getTrangThaiId());
        assertEquals(0, hopDong.getSoThangGiaHan());
        assertEquals(BigDecimal.ZERO, hopDong.getTienThueGiaHan());
        assertNull(hopDong.getNgayDuKienTraGoc());
        assertNull(hopDong.getNgayYeuCauGiaHan());
        assertNull(hopDong.getLyDoGiaHan());

        // Verify admin notification
        verify(thongBaoService).taoThongBao(any(ThongBaoRequest.class), eq(100));
    }

    @Test
    void testDuyetGiaHan_Approve_Success() {
        // Arrange
        hopDong.setTrangThaiId(15);
        hopDong.setSoThangGiaHan(3);
        hopDong.setTienThueGiaHan(new BigDecimal("3000000.00"));
        
        DuyetGiaHanRequest req = new DuyetGiaHanRequest();
        req.setDongY(true);

        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act
        adminHopDongService.duyetGiaHan(1, req);

        // Assert
        assertEquals(4, hopDong.getTrangThaiId()); // Quay về đang thuê
        assertTrue(hopDong.getDaGiaHan());
        // Tra moi = 1/7/2026 + 3 months = 1/10/2026
        assertEquals(LocalDateTime.of(2026, 10, 1, 0, 0), hopDong.getNgayDuKienTra());
        // Tong tien thue = 5,000,000 + 3,000,000 = 8,000,000
        assertEquals(new BigDecimal("8000000.00"), hopDong.getTongTienThue());

        // Verify notifications to KH & Thu Kho
        verify(thongBaoService, times(2)).taoThongBao(any(ThongBaoRequest.class), eq(1));
    }

    @Test
    void testDuyetGiaHan_Reject_Success() {
        // Arrange
        hopDong.setTrangThaiId(15);
        hopDong.setSoThangGiaHan(3);
        hopDong.setTienThueGiaHan(new BigDecimal("3000000.00"));
        hopDong.setNgayDuKienTraGoc(LocalDateTime.of(2026, 7, 1, 0, 0));
        hopDong.setLyDoGiaHan("Lý do");
        hopDong.setNgayYeuCauGiaHan(LocalDateTime.now());

        DuyetGiaHanRequest req = new DuyetGiaHanRequest();
        req.setDongY(false);
        req.setLyDoTuChoi("Thiet bi can bao tri dinh ky");

        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act
        adminHopDongService.duyetGiaHan(1, req);

        // Assert
        assertEquals(4, hopDong.getTrangThaiId());
        assertEquals("Thiet bi can bao tri dinh ky", hopDong.getLyDoTuChoiGiaHan());
        assertFalse(hopDong.getDaGiaHan());
        assertEquals(0, hopDong.getSoThangGiaHan());
        assertEquals(BigDecimal.ZERO, hopDong.getTienThueGiaHan());
        assertNull(hopDong.getNgayDuKienTraGoc());
        assertNull(hopDong.getLyDoGiaHan());
        assertNull(hopDong.getNgayYeuCauGiaHan());

        // Verify notification to KH
        verify(thongBaoService).taoThongBao(any(ThongBaoRequest.class), eq(1));
    }

    @Test
    void testDuyetGiaHan_Reject_NoReason() {
        // Arrange
        hopDong.setTrangThaiId(15);
        DuyetGiaHanRequest req = new DuyetGiaHanRequest();
        req.setDongY(false);
        req.setLyDoTuChoi("");

        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            adminHopDongService.duyetGiaHan(1, req)
        );
        assertEquals("Vui lòng nhập lý do từ chối", ex.getMessage());
    }
}
