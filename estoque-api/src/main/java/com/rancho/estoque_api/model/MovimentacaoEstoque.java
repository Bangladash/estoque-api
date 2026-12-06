package com.rancho.estoque_api.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "movimentacoes_estoque")
public class MovimentacaoEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "alimento_id", nullable = false)
    private Alimento alimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDeposito tipoDeposito;

    @Column(nullable = false)
    private Integer quantidadeGasta;

    @Column(nullable = false)
    private LocalDate dataMovimentacao;

    private String responsavelNomeGuerra;
}