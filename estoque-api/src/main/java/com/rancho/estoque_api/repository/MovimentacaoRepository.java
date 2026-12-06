package com.rancho.estoque_api.repository;

import com.rancho.estoque_api.model.MovimentacaoEstoque;
import com.rancho.estoque_api.model.TipoDeposito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MovimentacaoRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    List<MovimentacaoEstoque> findByTipoDepositoAndDataMovimentacaoBetween(
            TipoDeposito tipoDeposito, LocalDate inicio, LocalDate fim);

    @Query("""
            SELECT COALESCE(SUM(m.quantidadeGasta), 0)
            FROM MovimentacaoEstoque m
            WHERE m.tipoDeposito = :deposito
              AND m.dataMovimentacao BETWEEN :inicio AND :fim
            """)
    Long somarGastoPorDepositoEPeriodo(
            @Param("deposito") TipoDeposito deposito,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );

    @Query("""
            SELECT COALESCE(SUM(m.quantidadeGasta), 0)
            FROM MovimentacaoEstoque m
            WHERE m.alimento.id = :alimentoId
              AND m.tipoDeposito = :deposito
              AND m.dataMovimentacao BETWEEN :inicio AND :fim
            """)
    Long somarGastoPorAlimentoDepositoEPeriodo(
            @Param("alimentoId") Long alimentoId,
            @Param("deposito") TipoDeposito deposito,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim
    );
}