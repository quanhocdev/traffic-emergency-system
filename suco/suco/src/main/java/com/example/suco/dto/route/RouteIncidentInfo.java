
package com.example.suco.dto.route;

public record RouteIncidentInfo(

        Long incidentId,

        String incidentType,

        String severity,

        String processingStatus,

        double distanceToRouteMeters,

        double impactRadiusMeters,

        boolean warning

) {
}
