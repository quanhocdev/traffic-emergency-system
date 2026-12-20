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
            boolean hasIncidentWarning,
            List<RouteIncidentInfo> incidents,
            List<List<Double>> coordinates) {
    }
}