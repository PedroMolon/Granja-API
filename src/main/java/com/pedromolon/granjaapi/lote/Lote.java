package com.pedromolon.granjaapi.lote;

import com.pedromolon.granjaapi.standard.Standard;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "tb_lote")
@Getter
@Setter
@NoArgsConstructor
public class Lote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "standard_id", nullable = false)
    private Standard standard;

    @Column(nullable = false, unique = true, length = 60)
    private String codigo;

    @Column(name = "data_alojamento", nullable = false)
    private LocalDate dataAlojamento;

    @Column(name = "quantidade_inicial", nullable = false)
    private int quantidadeInicial;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusLote status = StatusLote.ATIVO;

    @Column(name = "data_finalizacao")
    private LocalDate dataFinalizacao;

    @Column(length = 60)
    private String galpao;

    @Column(length = 120)
    private String origem;

}
