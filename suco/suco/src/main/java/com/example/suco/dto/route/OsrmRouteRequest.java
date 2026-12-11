
package com.example.suco.dto.route;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record OsrmRouteRequest(

        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double startLongitude,

        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double startLatitude,

        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double endLongitude,

        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double endLatitude

) {
}
