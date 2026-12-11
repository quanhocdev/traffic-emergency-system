
package com.example.suco.service.route;

import com.example.suco.dto.route.OsrmRouteRequest;
import com.example.suco.dto.route.OsrmRouteResponse;
import com.example.suco.dto.route.RouteSearchResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Service
public class OsrmRouteService {

    private final RestClient restClient;

    public OsrmRouteService(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://router.project-osrm.org")
                .build();
    }

    public RouteSearchResponse searchRoutes(
            OsrmRouteRequest request,
            String profile) {

        validateProfile(profile);

        String coordinates = request.startLongitude() + ","
                + request.startLatitude() + ";"
                + request.endLongitude() + ","
                + request.endLatitude();

        String url = "/route/v1/" + profile + "/" + coordinates;

        OsrmRouteResponse osrmResponse;

        try {
            osrmResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(url)
                            .queryParam("alternatives", "true")
                            .queryParam("overview", "full")
                            .queryParam("geometries", "geojson")
                            .queryParam("steps", "false")
                            .build())
                    .retrieve()
                    .body(OsrmRouteResponse.class);

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Không thể kết nối đến dịch vụ OSRM",
                    e);
        }

        if (osrmResponse == null || !"Ok".equals(osrmResponse.code())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "OSRM không tìm được tuyến đường");
        }

        List<OsrmRouteResponse.Route> osrmRoutes = osrmResponse.routes();

        if (osrmRoutes == null || osrmRoutes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Không tìm thấy tuyến đường phù hợp");
        }

        List<RouteSearchResponse.RouteInfo> routes = java.util.stream.IntStream.range(0, osrmRoutes.size())
                .mapToObj(index -> {
                    OsrmRouteResponse.Route route = osrmRoutes.get(index);

                    return new RouteSearchResponse.RouteInfo(
                            index,
                            route.distance(),
                            route.duration(),
                            route.geometry().coordinates());
                })
                .toList();

        return new RouteSearchResponse(
                osrmResponse.code(),
                routes.size(),
                routes);
    }

    private void validateProfile(String profile) {
        if (profile == null ||
                !List.of("driving", "cycling", "walking").contains(profile)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Profile chỉ được là driving, cycling hoặc walking");
        }
    }
}
