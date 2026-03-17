package com.praveen.logistics.service;

import com.praveen.logistics.dto.CreateRouteRequest;
import com.praveen.logistics.entity.Route;
import com.praveen.logistics.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;

    public Route createRoute(CreateRouteRequest request) {

        Route route = Route.builder()
                .routeName(request.getRouteName())
                .startLocation(request.getStartLocation())
                .endLocation(request.getEndLocation())
                .distance(request.getDistance())
                .estimatedTime(request.getEstimatedTime())
                .build();

        return routeRepository.save(route);
    }
}