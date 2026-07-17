package com.example.device_apisever.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DuyetThanhLyRequest {
    @NotNull(message = "Phải chọn đồng ý hoặc từ chối")
    private Boolean dongY;
    private String lyDoTuChoi; // Bắt buộc khi dongY = false
}
