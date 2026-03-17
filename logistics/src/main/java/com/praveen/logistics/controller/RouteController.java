package com.praveen.logistics.controller;

import com.praveen.logistics.dto.CreateRouteRequest;
import com.praveen.logistics.entity.Route;
import com.praveen.logistics.service.RouteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @PostMapping
    public Route createRoute(@Valid @RequestBody CreateRouteRequest request) {
        return routeService.createRoute(request);
    }
}