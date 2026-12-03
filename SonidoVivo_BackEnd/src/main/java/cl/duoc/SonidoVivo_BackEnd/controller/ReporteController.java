package cl.duoc.SonidoVivo_BackEnd.controller;

import cl.duoc.SonidoVivo_BackEnd.dto.ReporteResponse;
import cl.duoc.SonidoVivo_BackEnd.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/reportes", "/api/reportes"})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reportes", description = "Métricas de ventas e indicadores del sistema")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Obtener reporte de ventas por período (SEMANA, MES, ANIO)")
    public ResponseEntity<ReporteResponse> obtenerReporte(
            @RequestParam(defaultValue = "SEMANA") String periodo) {
        return ResponseEntity.ok(reporteService.generarReporte(periodo));
    }
}
