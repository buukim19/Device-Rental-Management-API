USE QuanLyThietBi;
GO

-- 1.1 Thêm trạng thái
IF NOT EXISTS (SELECT 1 FROM TrangThaiHopDong WHERE TrangThaiID = 13)
    INSERT INTO TrangThaiHopDong (TrangThaiID, TenTrangThai) VALUES (13, N'Chờ duyệt thanh lý');
IF NOT EXISTS (SELECT 1 FROM TrangThaiHopDong WHERE TrangThaiID = 15)
    INSERT INTO TrangThaiHopDong (TrangThaiID, TenTrangThai) VALUES (15, N'Chờ duyệt gia hạn');
GO

-- 1.2 Thêm cột vào HopDongThue
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'PhiThanhLyTruocHan' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD PhiThanhLyTruocHan DECIMAL(18,2) NULL;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'LyDoThanhLy' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD LyDoThanhLy NVARCHAR(500) NULL;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'NgayYeuCauThanhLy' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD NgayYeuCauThanhLy DATETIME NULL;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'LyDoTuChoiThanhLy' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD LyDoTuChoiThanhLy NVARCHAR(500) NULL;

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'SoThangGiaHan' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD SoThangGiaHan INT NULL DEFAULT 0;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'TienThueGiaHan' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD TienThueGiaHan DECIMAL(18,2) NULL DEFAULT 0;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'NgayDuKienTraGoc' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD NgayDuKienTraGoc DATETIME NULL;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'NgayYeuCauGiaHan' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD NgayYeuCauGiaHan DATETIME NULL;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'LyDoGiaHan' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD LyDoGiaHan NVARCHAR(500) NULL;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'DaGiaHan' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD DaGiaHan BIT NOT NULL DEFAULT 0;
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE Name = N'LyDoTuChoiGiaHan' AND Object_ID = Object_ID(N'HopDongThue'))
    ALTER TABLE HopDongThue ADD LyDoTuChoiGiaHan NVARCHAR(500) NULL;
GO

-- 1.3 Thêm cấu hình
IF NOT EXISTS (SELECT 1 FROM CauHinhHopDong WHERE MaCauHinh = 'PHI_THANH_LY_PHAN_TRAM')
    INSERT INTO CauHinhHopDong (MaCauHinh, GiaTri, MoTa, NgayCapNhat) 
    VALUES ('PHI_THANH_LY_PHAN_TRAM', 15.00, N'Phí thanh lý trước hạn (% tiền thuê còn lại)', GETDATE());
GO
