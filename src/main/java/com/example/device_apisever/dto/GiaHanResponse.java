package com.example.device_apisever.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiaHanResponse {
    private Integer hopDongId;
    private String trangThai;
    private Integer soThangGiaHan;
    private BigDecimal tienThueGiaHan;
    private LocalDateTime ngayDuKienTraMoi;
}
