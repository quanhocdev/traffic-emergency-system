package com.example.suco.service.route;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RouteDistanceService {

    private static final double EARTH_RADIUS_METERS = 6_371_000;

    /**
     * Tính khoảng cách ngắn nhất từ một sự cố đến tuyến đường.
     *
     * incidentLongitude: kinh độ sự cố
     * incidentLatitude: vĩ độ sự cố
     * coordinates: danh sách tọa độ tuyến đường từ OSRM
     * mỗi phần tử có dạng [longitude, latitude]
     *
     * Kết quả: khoảng cách tính bằng mét.
     */
    public double calculateDistanceToRoute(
            double incidentLongitude,
            double incidentLatitude,
            List<List<Double>> coordinates) {

        if (!isValidCoordinate(incidentLongitude, incidentLatitude)
                || coordinates == null
                || coordinates.isEmpty()) {
            return Double.POSITIVE_INFINITY;
        }

        double incidentLatRad = Math.toRadians(incidentLatitude);
        double longitudeScale = Math.cos(incidentLatRad)
                * EARTH_RADIUS_METERS;

        double minDistance = Double.POSITIVE_INFINITY;

        // Trường hợp tuyến đường chỉ có một tọa độ.
        if (coordinates.size() == 1) {
            List<Double> point = coordinates.get(0);

            if (isValidPoint(point)) {
                return haversineDistance(
                        incidentLongitude,
                        incidentLatitude,
                        point.get(0),
                        point.get(1));
            }

            return Double.POSITIVE_INFINITY;
        }

        // Duyệt qua từng đoạn nối giữa hai tọa độ liên tiếp.
        for (int i = 0; i < coordinates.size() - 1; i++) {

            List<Double> pointA = coordinates.get(i);
            List<Double> pointB = coordinates.get(i + 1);

            if (!isValidPoint(pointA) || !isValidPoint(pointB)) {
                continue;
            }

            double ax = Math.toRadians(
                    pointA.get(0) - incidentLongitude) * longitudeScale;

            double ay = Math.toRadians(
                    pointA.get(1) - incidentLatitude) * EARTH_RADIUS_METERS;

            double bx = Math.toRadians(
                    pointB.get(0) - incidentLongitude) * longitudeScale;

            double by = Math.toRadians(
                    pointB.get(1) - incidentLatitude) * EARTH_RADIUS_METERS;

            // Vector từ A đến B.
            double dx = bx - ax;
            double dy = by - ay;

            double segmentLengthSquared = dx * dx + dy * dy;

            double t;

            if (segmentLengthSquared == 0) {
                t = 0;
            } else {
                // Chiếu điểm sự cố (gốc tọa độ) lên đoạn AB.
                t = -(ax * dx + ay * dy) / segmentLengthSquared;

                // Giới hạn hình chiếu nằm trong đoạn AB.
                t = Math.max(0, Math.min(1, t));
            }

            // Tọa độ điểm gần sự cố nhất trên đoạn AB.
            double closestX = ax + t * dx;
            double closestY = ay + t * dy;

            double distance = Math.sqrt(
                    closestX * closestX + closestY * closestY);

            minDistance = Math.min(minDistance, distance);
        }

        return minDistance;
    }

    private boolean isValidPoint(List<Double> point) {
        return point != null
                && point.size() >= 2
                && point.get(0) != null
                && point.get(1) != null
                && isValidCoordinate(point.get(0), point.get(1));
    }

    private boolean isValidCoordinate(double longitude, double latitude) {
        return Double.isFinite(longitude)
                && Double.isFinite(latitude)
                && longitude >= -180
                && longitude <= 180
                && latitude >= -90
                && latitude <= 90;
    }

    private double haversineDistance(
            double lon1,
            double lat1,
            double lon2,
            double lat2) {

        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);

        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1Rad)
                        * Math.cos(lat2Rad)
                        * Math.sin(deltaLon / 2)
                        * Math.sin(deltaLon / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }
}