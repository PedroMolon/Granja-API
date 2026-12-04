package com.pedromolon.granjaapi;

import com.pedromolon.granjaapi.empresa.Empresa;
import com.pedromolon.granjaapi.empresa.EmpresaRepository;
import com.pedromolon.granjaapi.standard.Metrica;
import com.pedromolon.granjaapi.standard.MetricaRepository;
import com.pedromolon.granjaapi.standard.Standard;
import com.pedromolon.granjaapi.standard.StandardRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ModeloStandardPersistenceTests {

    @Autowired
    private EmpresaRepository empresas;

    @Autowired
    private StandardRepository standards;

    @Autowired
    private MetricaRepository metricas;

    @Autowired
    private EntityManager entityManager;

    @Test
    void salvaEReleEmpresaStandardEMetrica() {
        var empresa = new Empresa();
        empresa.setNome("Lohmann");
        empresas.save(empresa);

        var standard = new Standard();
        standard.setEmpresa(empresa);
        standard.setNome("Brown-Lite");
        standard.setToleranciaPercentual(new BigDecimal("5"));
        standards.save(standard);

        var metrica = new Metrica();
        metrica.setStandard(standard);
        metrica.setSemana(5);
        metrica.setPesoEsperadoG(new BigDecimal("360"));
        metrica.setPesoMinG(new BigDecimal("347"));
        metrica.setPesoMaxG(new BigDecimal("373"));
        metrica.setConsumoGAveDia(new BigDecimal("35"));
        metricas.save(metrica);

        entityManager.flush();
        entityManager.clear();

        var relida = metricas.findById(metrica.getId()).orElseThrow();

        assertThat(relida.getSemana()).isEqualTo(5);
        assertThat(relida.getPesoEsperadoG()).isEqualByComparingTo("360");
        assertThat(relida.getPesoMinG()).isEqualByComparingTo("347");
        assertThat(relida.getPesoMaxG()).isEqualByComparingTo("373");
        assertThat(relida.getConsumoGAveDia()).isEqualByComparingTo("35");
        assertThat(relida.getEnergiaKjAveDia()).isNull();
        assertThat(relida.getConsumoAcumuladoG()).isNull();
        assertThat(relida.getStandard().getNome()).isEqualTo("Brown-Lite");
        assertThat(relida.getStandard().getToleranciaPercentual()).isEqualByComparingTo("5");
        assertThat(relida.getStandard().getEmpresa().getNome()).isEqualTo("Lohmann");
    }

}
