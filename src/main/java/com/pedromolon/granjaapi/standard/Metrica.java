package com.pedromolon.granjaapi.standard;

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

@Entity
@Table(name = "tb_metrica")
@Getter
@Setter
@NoArgsConstructor
public class Metrica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "standard_id", nullable = false)
    private Standard standard;

    @Column(nullable = false)
    private int semana;

    @Column(name = "peso_esperado_g", nullable = false, precision = 8, scale = 2)
    private BigDecimal pesoEsperadoG;

    @Column(name = "peso_min_g", precision = 8, scale = 2)
    private BigDecimal pesoMinG;

    @Column(name = "peso_max_g", precision = 8, scale = 2)
    private BigDecimal pesoMaxG;

    @Column(name = "energia_kj_ave_dia", precision = 8, scale = 2)
    private BigDecimal energiaKjAveDia;

    @Column(name = "consumo_g_ave_dia", precision = 8, scale = 2)
    private BigDecimal consumoGAveDia;

    @Column(name = "consumo_acumulado_g", precision = 8, scale = 2)
    private BigDecimal consumoAcumuladoG;

}
