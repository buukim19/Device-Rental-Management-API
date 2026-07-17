package com.example.device_apisever;

import com.example.device_apisever.dto.DuyetThanhLyRequest;
import com.example.device_apisever.dto.ThanhLyRequest;
import com.example.device_apisever.dto.ThanhLyResponse;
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
class ThanhLyServiceTest {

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
                .ngayDuKienTra(LocalDateTime.now().plusDays(60)) // 60 ngày còn lại (2 tháng)
                .build();
    }

    @Test
    void testYeuCauThanhLy_Success() {
        // Arrange
        ThanhLyRequest req = new ThanhLyRequest();
        req.setLyDoThanhLy("Khong co nhu cau dung nua");

        when(nguoiDungRepo.findByTaiKhoan("customer1")).thenReturn(Optional.of(khach));
        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));
        
        CauHinhHopDong ch = CauHinhHopDong.builder().maCauHinh("PHI_THANH_LY_PHAN_TRAM").giaTri(new BigDecimal("15.00")).build();
        when(cauHinhRepo.findByMaCauHinh("PHI_THANH_LY_PHAN_TRAM")).thenReturn(Optional.of(ch));

        ChiTietThueThietBi ct = ChiTietThueThietBi.builder()
                .hopDongId(1)
                .giaThueThang(new BigDecimal("1000000.00")) // 1,000,000 VND / month
                .build();
        when(chiTietRepo.findByHopDongId(1)).thenReturn(Collections.singletonList(ct));
        when(trangThaiRepo.findById(13)).thenReturn(Optional.of(new TrangThaiHopDong(13, "Chờ duyệt thanh lý")));

        // Act
        ThanhLyResponse res = hopDongService.yeuCauThanhLy("customer1", 1, req);

        // Assert
        assertNotNull(res);
        assertEquals(13, hopDong.getTrangThaiId());
        assertEquals("Khong co nhu cau dung nua", hopDong.getLyDoThanhLy());
        assertNotNull(hopDong.getNgayYeuCauThanhLy());
        
        // 60 days remaining -> ceil(60/30) = 2 months
        assertEquals(2, res.getSoThangConLai());
        // 2 months * 1,000,000 = 2,000,000 VND
        assertEquals(new BigDecimal("2000000.00"), res.getTienThueConLai());
        // 15% of 2,000,000 = 300,000 VND
        assertEquals(new BigDecimal("300000.00"), res.getPhiThanhLyDuKien());
        assertEquals(new BigDecimal("300000.00"), hopDong.getPhiThanhLyTruocHan());

        // Verify notifications
        verify(thongBaoService, times(2)).taoThongBao(any(ThongBaoRequest.class), eq(100));
    }

    @Test
    void testYeuCauThanhLy_WrongState() {
        // Arrange
        hopDong.setTrangThaiId(3); // Chờ nhận thiết bị
        ThanhLyRequest req = new ThanhLyRequest();
        req.setLyDoThanhLy("Test");

        when(nguoiDungRepo.findByTaiKhoan("customer1")).thenReturn(Optional.of(khach));
        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> 
            hopDongService.yeuCauThanhLy("customer1", 1, req)
        );
        assertEquals("Chỉ có thể thanh lý khi hợp đồng đang cho thuê", ex.getMessage());
    }

    @Test
    void testHuyYeuCauThanhLy_Success() {
        // Arrange
        hopDong.setTrangThaiId(13); // Chờ duyệt thanh lý
        hopDong.setLyDoThanhLy("Lý do");
        hopDong.setNgayYeuCauThanhLy(LocalDateTime.now());
        hopDong.setPhiThanhLyTruocHan(new BigDecimal("300000"));

        when(nguoiDungRepo.findByTaiKhoan("customer1")).thenReturn(Optional.of(khach));
        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act
        hopDongService.huyYeuCauThanhLy("customer1", 1);

        // Assert
        assertEquals(4, hopDong.getTrangThaiId());
        assertNull(hopDong.getLyDoThanhLy());
        assertNull(hopDong.getNgayYeuCauThanhLy());
        assertNull(hopDong.getPhiThanhLyTruocHan());

        // Verify admin notification
        ArgumentCaptor<ThongBaoRequest> captor = ArgumentCaptor.forClass(ThongBaoRequest.class);
        verify(thongBaoService).taoThongBao(captor.capture(), eq(100));
        assertEquals(2, captor.getValue().getLoaiThongBao());
        assertEquals(1, captor.getValue().getVaiTroNhanId());
        assertTrue(captor.getValue().getNoiDung().contains("đã hủy yêu cầu thanh lý"));
    }

    @Test
    void testDuyetThanhLy_Approve_Success() {
        // Arrange
        hopDong.setTrangThaiId(13); // Chờ duyệt thanh lý
        DuyetThanhLyRequest req = new DuyetThanhLyRequest();
        req.setDongY(true);

        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act
        adminHopDongService.duyetThanhLy(1, req);

        // Assert
        assertEquals(8, hopDong.getTrangThaiId()); // Đã thu hồi TB
        assertNotNull(hopDong.getNgayTraThucTe());

        // Verify notifications sent to KH, Thu Kho, KTV
        verify(thongBaoService, times(3)).taoThongBao(any(ThongBaoRequest.class), eq(1));
    }

    @Test
    void testDuyetThanhLy_Reject_Success() {
        // Arrange
        hopDong.setTrangThaiId(13); // Chờ duyệt thanh lý
        hopDong.setLyDoThanhLy("Lý do");
        hopDong.setPhiThanhLyTruocHan(new BigDecimal("300000"));
        hopDong.setNgayYeuCauThanhLy(LocalDateTime.now());

        DuyetThanhLyRequest req = new DuyetThanhLyRequest();
        req.setDongY(false);
        req.setLyDoTuChoi("Chưa đủ thời gian thuê tối thiểu");

        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act
        adminHopDongService.duyetThanhLy(1, req);

        // Assert
        assertEquals(4, hopDong.getTrangThaiId()); // Quay về đang thuê
        assertEquals("Chưa đủ thời gian thuê tối thiểu", hopDong.getLyDoTuChoiThanhLy());
        assertNull(hopDong.getPhiThanhLyTruocHan());
        assertNull(hopDong.getLyDoThanhLy());
        assertNull(hopDong.getNgayYeuCauThanhLy());

        // Verify notification to KH
        ArgumentCaptor<ThongBaoRequest> captor = ArgumentCaptor.forClass(ThongBaoRequest.class);
        verify(thongBaoService).taoThongBao(captor.capture(), eq(1));
        assertEquals(1, captor.getValue().getLoaiThongBao());
        assertEquals(100, captor.getValue().getNguoiDungNhanId());
        assertTrue(captor.getValue().getNoiDung().contains("bị từ chối"));
    }

    @Test
    void testDuyetThanhLy_Reject_NoReason() {
        // Arrange
        hopDong.setTrangThaiId(13); // Chờ duyệt thanh lý
        DuyetThanhLyRequest req = new DuyetThanhLyRequest();
        req.setDongY(false);
        req.setLyDoTuChoi(""); // empty reason

        when(hopDongRepo.findById(1)).thenReturn(Optional.of(hopDong));

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            adminHopDongService.duyetThanhLy(1, req)
        );
        assertEquals("Vui lòng nhập lý do từ chối", ex.getMessage());
    }
}
