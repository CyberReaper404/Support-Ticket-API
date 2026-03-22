package com.example.supportticketapi.controller;

import com.example.supportticketapi.dto.response.DashboardMetricsResponse;
import com.example.supportticketapi.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Métricas operacionais de chamados")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/metrics")
    @PreAuthorize("hasAuthority('dashboard:read')")
    @Operation(summary = "Obter métricas do dashboard")
    public DashboardMetricsResponse getMetrics() {
        return dashboardService.getMetrics();
    }
}
