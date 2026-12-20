
package com.example.suco.dto.suco.baocao.truso;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class BanKinhAnhHuongRequestDTO {

    @NotNull(message = "Bán kính ảnh hưởng không được để trống")
    @PositiveOrZero(message = "Bán kính ảnh hưởng không được âm")
    private Double banKinhAnhHuong;

    public Double getBanKinhAnhHuong() {
        return banKinhAnhHuong;
    }

    public void setBanKinhAnhHuong(Double banKinhAnhHuong) {
        this.banKinhAnhHuong = banKinhAnhHuong;
    }
}
