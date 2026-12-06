package com.rancho.estoque_api.controller;

import com.rancho.estoque_api.dto.RegistrarConsumoDTO;
import com.rancho.estoque_api.dto.ResumoGastoDTO;
import com.rancho.estoque_api.model.MovimentacaoEstoque;
import com.rancho.estoque_api.model.TipoDeposito;
import com.rancho.estoque_api.service.ConsumoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/consumo")
public class ConsumoController {

    private final ConsumoService consumoService;

    public ConsumoController(ConsumoService consumoService) {
        this.consumoService = consumoService;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoEstoque> registrar(@RequestBody @Valid RegistrarConsumoDTO dto,
                                                         Authentication auth) {
        String responsavel = auth != null ? auth.getName() : "SISTEMA";
        return ResponseEntity.status(HttpStatus.CREATED).body(consumoService.registrarSaida(dto, responsavel));
    }

    @GetMapping("/resumo/semanal")
    public ResponseEntity<ResumoGastoDTO> semanal(
            @RequestParam(defaultValue = "QR") TipoDeposito deposito,
            @RequestParam(required = false) Long alimentoId) {
        return ResponseEntity.ok(consumoService.gastoSemanal(deposito, alimentoId));
    }

    @GetMapping("/resumo/mensal")
    public ResponseEntity<ResumoGastoDTO> mensal(
            @RequestParam(defaultValue = "QR") TipoDeposito deposito,
            @RequestParam(required = false) Long alimentoId) {
        return ResponseEntity.ok(consumoService.gastoMensal(deposito, alimentoId));
    }

    @GetMapping
    public ResponseEntity<List<MovimentacaoEstoque>> historico(
            @RequestParam(defaultValue = "QR") TipoDeposito deposito,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(consumoService.listarPorPeriodo(deposito, inicio, fim));
    }
}