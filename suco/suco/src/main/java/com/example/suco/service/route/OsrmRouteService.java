package com.example.suco.service.route;

import com.example.suco.dto.route.OsrmRouteRequest;
import com.example.suco.dto.route.OsrmRouteResponse;
import com.example.suco.dto.route.RouteIncidentInfo;
import com.example.suco.dto.route.RouteSearchResponse;
import com.example.suco.model.BaoCaoSuCo;
import com.example.suco.model.enums.TrangThaiXuLy;
import com.example.suco.repository.suco.baocao.SuCoAdminRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class OsrmRouteService {

    private final RestClient restClient;
    private final SuCoAdminRepository reportRepository;
    private final RouteDistanceService routeDistanceService;

    public OsrmRouteService(
            RestClient.Builder builder,
            SuCoAdminRepository reportRepository,
            RouteDistanceService routeDistanceService) {

        this.restClient = builder
                .baseUrl("https://router.project-osrm.org")
                .build();

        this.reportRepository = reportRepository;
        this.routeDistanceService = routeDistanceService;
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

        // 1. Gọi OSRM để tìm các tuyến đường.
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

        // 2. Lấy các sự cố đang xử lý và đã được xác minh bán kính ảnh hưởng.
        List<BaoCaoSuCo> incidents = reportRepository.findIncidentsForRouteCheck(
                TrangThaiXuLy.DANG_XU_LY);

        // 3. Kiểm tra từng tuyến đường với danh sách sự cố.
        List<RouteSearchResponse.RouteInfo> routes = IntStream.range(0, osrmRoutes.size())
                .mapToObj(index -> {

                    OsrmRouteResponse.Route route = osrmRoutes.get(index);

                    List<List<Double>> routeCoordinates = route.geometry().coordinates();

                    List<RouteIncidentInfo> warnings = new ArrayList<>();

                    for (BaoCaoSuCo incident : incidents) {

                        double distance = routeDistanceService.calculateDistanceToRoute(
                                incident.getKinhDo(),
                                incident.getViDo(),
                                routeCoordinates);

                        double impactRadius = incident.getBanKinhAnhHuong();

                        // 4. Nếu sự cố nằm trong bán kính ảnh hưởng,
                        // thêm vào danh sách cảnh báo.
                        if (distance <= impactRadius) {

                            warnings.add(new RouteIncidentInfo(
                                    incident.getId(),
                                    incident.getLoaiSuCo() != null
                                            ? incident.getLoaiSuCo().getTen()
                                            : "Không xác định",
                                    incident.getMucDoSuCo() != null
                                            ? incident.getMucDoSuCo().name()
                                            : "NONE",
                                    incident.getTrangThaiXuLy() != null
                                            ? incident.getTrangThaiXuLy().name()
                                            : "UNKNOWN",
                                    distance,
                                    impactRadius,
                                    true));
                        }
                    }

                    return new RouteSearchResponse.RouteInfo(
                            index,
                            route.distance(),
                            route.duration(),
                            !warnings.isEmpty(),
                            warnings,
                            routeCoordinates);
                })
                .toList();

        // 5. Trả về các tuyến đường kèm cảnh báo sự cố.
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