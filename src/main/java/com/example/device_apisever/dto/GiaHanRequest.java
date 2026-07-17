package com.example.device_apisever.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GiaHanRequest {
    @NotNull(message = "Số tháng gia hạn không được để trống")
    @Min(value = 1, message = "Gia hạn tối thiểu 1 tháng")
    @Max(value = 12, message = "Gia hạn tối đa 12 tháng")
    private Integer soThangGiaHan;
    private String lyDoGiaHan;
}
