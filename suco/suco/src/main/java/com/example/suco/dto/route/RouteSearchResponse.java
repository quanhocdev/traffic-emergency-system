
package com.example.suco.dto.route;

import java.util.List;

public record RouteSearchResponse(
        String code,
        int totalRoutes,
        List<RouteInfo> routes) {

    public record RouteInfo(
            int routeIndex,
            double distanceMeters,
            double durationSeconds,
            List<List<Double>> coordinates) {
    }
}
