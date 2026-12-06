package com.rancho.estoque_api.service;

import com.rancho.estoque_api.dto.RegistrarConsumoDTO;
import com.rancho.estoque_api.dto.ResumoGastoDTO;
import com.rancho.estoque_api.model.Alimento;
import com.rancho.estoque_api.model.MovimentacaoEstoque;
import com.rancho.estoque_api.model.TipoDeposito;
import com.rancho.estoque_api.repository.AlimentoRepository;
import com.rancho.estoque_api.repository.MovimentacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class ConsumoService {

    private final AlimentoRepository alimentoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public ConsumoService(AlimentoRepository alimentoRepository,
                          MovimentacaoRepository movimentacaoRepository) {
        this.alimentoRepository = alimentoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public MovimentacaoEstoque registrarSaida(RegistrarConsumoDTO dto, String responsavelNomeGuerra) {
        Alimento alimento = alimentoRepository.findById(dto.alimentoId())
                .orElseThrow(() -> new RuntimeException("Alimento não encontrado."));

        if (alimento.getQuantidade() < dto.quantidadeGasta()) {
            throw new RuntimeException("Quantidade insuficiente em estoque.");
        }

        alimento.setQuantidade(alimento.getQuantidade() - dto.quantidadeGasta());
        alimentoRepository.save(alimento);

        MovimentacaoEstoque mov = new MovimentacaoEstoque();
        mov.setAlimento(alimento);
        mov.setTipoDeposito(alimento.getTipoDeposito());
        mov.setQuantidadeGasta(dto.quantidadeGasta());
        mov.setDataMovimentacao(dto.dataMovimentacao() != null ? dto.dataMovimentacao() : LocalDate.now());
        mov.setResponsavelNomeGuerra(responsavelNomeGuerra);

        return movimentacaoRepository.save(mov);
    }

    public ResumoGastoDTO gastoSemanal(TipoDeposito deposito, Long alimentoId) {
        LocalDate hoje = LocalDate.now();
        LocalDate inicioSemana = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate fimSemana = hoje.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        long total = calcularTotal(deposito, alimentoId, inicioSemana, fimSemana);
        return new ResumoGastoDTO("SEMANA", deposito.name(), total);
    }

    public ResumoGastoDTO gastoMensal(TipoDeposito deposito, Long alimentoId) {
        LocalDate hoje = LocalDate.now();
        LocalDate inicioMes = hoje.withDayOfMonth(1);
        LocalDate fimMes = hoje.with(TemporalAdjusters.lastDayOfMonth());

        long total = calcularTotal(deposito, alimentoId, inicioMes, fimMes);
        return new ResumoGastoDTO("MES", deposito.name(), total);
    }

    public List<MovimentacaoEstoque> listarPorPeriodo(TipoDeposito deposito, LocalDate inicio, LocalDate fim) {
        return movimentacaoRepository.findByTipoDepositoAndDataMovimentacaoBetween(deposito, inicio, fim);
    }

    private long calcularTotal(TipoDeposito deposito, Long alimentoId, LocalDate inicio, LocalDate fim) {
        if (alimentoId != null) {
            return movimentacaoRepository.somarGastoPorAlimentoDepositoEPeriodo(alimentoId, deposito, inicio, fim);
        }
        return movimentacaoRepository.somarGastoPorDepositoEPeriodo(deposito, inicio, fim);
    }
}