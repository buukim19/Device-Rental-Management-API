package com.example.device_apisever.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThanhLyResponse {
    private Integer hopDongId;
    private String trangThai;
    private BigDecimal phiThanhLyDuKien;
    private BigDecimal tienThueConLai;
    private Integer soThangConLai;
}
