package com.easyjet.turnperformance.api;

import com.easyjet.turnperformance.api.dto.AirportDetailPerformanceResponse;
import com.easyjet.turnperformance.api.dto.AirportListPerformanceResponse;
import com.easyjet.turnperformance.api.dto.AirportSlaResponse;
import com.easyjet.turnperformance.api.error.ApiErrorResponse;
import com.easyjet.turnperformance.service.SlaService;
import com.easyjet.turnperformance.service.TurnQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * HTTP adapter for airport SLA and performance endpoints.
 * Delegates business work to services.
 */
@RestController
@RequestMapping("/api/airports")
@Tag(name = "Airports", description = "Airport SLA and turn performance APIs")
public class AirportController {

    private final SlaService slaService;
    private final TurnQueryService turnQueryService;

    public AirportController(SlaService slaService, TurnQueryService turnQueryService) {
        this.slaService = slaService;
        this.turnQueryService = turnQueryService;
    }

    @Operation(summary = "List airport SLAs", description = "Returns target turn times for all configured airports.")
    @ApiResponse(responseCode = "200", description = "SLA definitions returned")
    @GetMapping("/slas")
    public ResponseEntity<List<AirportSlaResponse>> getAirportSlas() {
        return ResponseEntity.ok(slaService.getAllAirportSlas());
    }

    @Operation(
            summary = "List airport performance",
            description = "Returns KPI summaries for every airport with turns in the inclusive date range.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Performance summaries returned"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid or missing date range",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/performance")
    public ResponseEntity<AirportListPerformanceResponse> getAirportListPerformance(
            @Parameter(description = "Inclusive start date (YYYY-MM-DD)", example = "2026-08-03", required = true)
            @RequestParam("from") LocalDate from,
            @Parameter(description = "Inclusive end date (YYYY-MM-DD)", example = "2026-08-09", required = true)
            @RequestParam("to") LocalDate to) {
        return ResponseEntity.ok(turnQueryService.getAirportListPerformance(from, to));
    }

    @Operation(
            summary = "Get airport performance detail",
            description = "Returns KPI summary plus turn and operation detail for one airport.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Airport performance returned"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid or missing date range",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Unknown airport code",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{airportCode}/performance")
    public ResponseEntity<AirportDetailPerformanceResponse> getAirportDetailPerformance(
            @Parameter(description = "Airport IATA code", example = "LGW", required = true)
            @PathVariable("airportCode") String airportCode,
            @Parameter(description = "Inclusive start date (YYYY-MM-DD)", example = "2026-08-03", required = true)
            @RequestParam("from") LocalDate from,
            @Parameter(description = "Inclusive end date (YYYY-MM-DD)", example = "2026-08-09", required = true)
            @RequestParam("to") LocalDate to) {
        return ResponseEntity.ok(turnQueryService.getAirportDetailPerformance(airportCode, from, to));
    }
}
