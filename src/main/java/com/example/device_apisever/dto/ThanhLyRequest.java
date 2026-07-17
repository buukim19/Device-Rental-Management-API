package com.example.device_apisever.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ThanhLyRequest {
    @NotBlank(message = "Lý do thanh lý không được để trống")
    private String lyDoThanhLy;
}
