package com.offket.eurekaserver.controller;

import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.shared.Application;
import com.netflix.eureka.EurekaServerContext;
import com.netflix.eureka.registry.PeerAwareInstanceRegistry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "Health", description = "Eureka Server health and status APIs")
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final EurekaServerContext eurekaServerContext;

    @Operation(summary = "Get Eureka server health status")
    @GetMapping("/server")
    public ResponseEntity<Map<String, Object>> getServerHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());
        health.put("serverId", "eureka-server");
        return ResponseEntity.ok(health);
    }

    @Operation(summary = "Get registered services summary")
    @GetMapping("/services")
    public ResponseEntity<Map<String, Object>> getServicesSummary() {
        PeerAwareInstanceRegistry registry = eurekaServerContext.getRegistry();
        List<Application> applications = registry.getApplications().getRegisteredApplications();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalApplications", applications.size());
        summary.put("totalInstances", applications.stream()
                .mapToInt(app -> app.getInstances().size())
                .sum());

        Map<String, Integer> serviceCounts = applications.stream()
                .collect(Collectors.toMap(
                        Application::getName,
                        app -> app.getInstances().size()
                ));

        summary.put("services", serviceCounts);

        // Count instances by status
        Map<String, Long> statusCounts = applications.stream()
                .flatMap(app -> app.getInstances().stream())
                .collect(Collectors.groupingBy(
                        instance -> instance.getStatus().name(),
                        Collectors.counting()
                ));

        summary.put("instancesByStatus", statusCounts);

        return ResponseEntity.ok(summary);
    }

    @Operation(summary = "Get all registered applications")
    @GetMapping("/applications")
    public ResponseEntity<List<Map<String, Object>>> getAllApplications() {
        PeerAwareInstanceRegistry registry = eurekaServerContext.getRegistry();
        List<Application> applications = registry.getApplications().getRegisteredApplications();

        List<Map<String, Object>> appList = applications.stream()
                .map(app -> {
                    Map<String, Object> appMap = new HashMap<>();
                    appMap.put("name", app.getName());
                    appMap.put("instanceCount", app.getInstances().size());
                    appMap.put("instances", app.getInstances().stream()
                            .map(instance -> {
                                Map<String, Object> instanceMap = new HashMap<>();
                                instanceMap.put("instanceId", instance.getInstanceId());
                                instanceMap.put("hostName", instance.getHostName());
                                instanceMap.put("ipAddress", instance.getIPAddr());
                                instanceMap.put("port", instance.getPort());
                                instanceMap.put("status", instance.getStatus().name());
                                instanceMap.put("healthCheckUrl", instance.getHealthCheckUrl());
                                instanceMap.put("homePageUrl", instance.getHomePageUrl());
                                instanceMap.put("statusPageUrl", instance.getStatusPageUrl());
                                return instanceMap;
                            })
                            .collect(Collectors.toList()));
                    return appMap;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(appList);
    }
}
