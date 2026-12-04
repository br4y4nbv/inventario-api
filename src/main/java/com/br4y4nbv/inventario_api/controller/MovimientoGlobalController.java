package com.br4y4nbv.inventario_api.controller;

import com.br4y4nbv.inventario_api.dto.MovimientoFiltro;
import com.br4y4nbv.inventario_api.dto.MovimientoResponse;
import com.br4y4nbv.inventario_api.model.TipoMovimiento;
import com.br4y4nbv.inventario_api.service.MovimientoService;
import com.br4y4nbv.inventario_api.util.Paginacion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Tag(name = "Movimientos", description = "Entradas, salidas y ajustes de stock. USER o ADMIN.")
public class MovimientoGlobalController {

    private final MovimientoService movimientoService;

    @GetMapping
    @Operation(summary = "Historial global de movimientos",
               description = "Movimientos de todos los productos, más recientes primero por defecto. "
                       + "Las fechas se interpretan en UTC.")
    @ApiResponse(responseCode = "400", description = "Tipo, orden o rango de fechas inválidos")
    public PagedModel<MovimientoResponse> historial(
            @Parameter(description = "ENTRADA, SALIDA o AJUSTE") @RequestParam(required = false) TipoMovimiento tipo,
            @Parameter(description = "Desde esta fecha (inclusive), formato AAAA-MM-DD")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Hasta esta fecha (inclusive), formato AAAA-MM-DD")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Campo de orden: fecha, cantidad o tipo") @RequestParam(required = false) String sort,
            @Parameter(description = "Dirección: asc o desc") @RequestParam(required = false) String dir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        var pageable = Paginacion.de(page, size, sort, dir,
                MovimientoController.CAMPOS_ORDEN, "fecha", Sort.Direction.DESC);
        return new PagedModel<>(movimientoService.historial(
                null, new MovimientoFiltro(tipo, desde, hasta), pageable));
    }
}