
package com.example.suco.controller.route;

import com.example.suco.dto.route.OsrmRouteRequest;
import com.example.suco.dto.route.RouteSearchResponse;
import com.example.suco.service.route.OsrmRouteService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private final OsrmRouteService osrmRouteService;

    public RouteController(OsrmRouteService osrmRouteService) {
        this.osrmRouteService = osrmRouteService;
    }

    @PostMapping("/search")
    public ResponseEntity<RouteSearchResponse> searchRoutes(
            @Valid @RequestBody OsrmRouteRequest request,
            @RequestParam(defaultValue = "driving") String profile) {
        RouteSearchResponse response = osrmRouteService.searchRoutes(request, profile);

        return ResponseEntity.ok(response);
    }
}
