package com.pedromolon.granjaapi.pesagem;

import com.pedromolon.granjaapi.lote.Lote;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tb_pesagem")
@Getter
@Setter
@NoArgsConstructor
public class Pesagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lote_id", nullable = false)
    private Lote lote;

    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "peso_medio_g", nullable = false, precision = 8, scale = 2)
    private BigDecimal pesoMedioG;

    @Column(name = "tamanho_amostra")
    private Integer tamanhoAmostra;

    @Column(length = 500)
    private String observacao;

}
