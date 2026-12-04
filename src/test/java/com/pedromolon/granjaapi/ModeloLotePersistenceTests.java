package com.pedromolon.granjaapi;

import com.pedromolon.granjaapi.empresa.Empresa;
import com.pedromolon.granjaapi.empresa.EmpresaRepository;
import com.pedromolon.granjaapi.lote.Lote;
import com.pedromolon.granjaapi.lote.LoteRepository;
import com.pedromolon.granjaapi.lote.StatusLote;
import com.pedromolon.granjaapi.standard.Standard;
import com.pedromolon.granjaapi.standard.StandardRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ModeloLotePersistenceTests {

    @Autowired
    private EmpresaRepository empresas;

    @Autowired
    private StandardRepository standards;

    @Autowired
    private LoteRepository lotes;

    @Autowired
    private EntityManager entityManager;

    @Test
    void salvaEReleLoteAtivo() {
        var lote = novoLote();
        lote.setGalpao("G1");

        var relido = salvarEReler(lote);

        assertThat(relido.getCodigo()).isEqualTo("L-001");
        assertThat(relido.getDataAlojamento()).isEqualTo(LocalDate.of(2026, 1, 5));
        assertThat(relido.getQuantidadeInicial()).isEqualTo(1000);
        assertThat(relido.getStatus()).isEqualTo(StatusLote.ATIVO);
        assertThat(relido.getDataFinalizacao()).isNull();
        assertThat(relido.getOrigem()).isNull();
        assertThat(relido.getGalpao()).isEqualTo("G1");
        assertThat(relido.getStandard().getNome()).isEqualTo("Brown-Lite");
        assertThat(relido.getStandard().getEmpresa().getNome()).isEqualTo("Lohmann");
    }

    @Test
    void salvaEReleLoteFinalizado() {
        var lote = novoLote();
        lote.setStatus(StatusLote.FINALIZADO);
        lote.setDataFinalizacao(LocalDate.of(2027, 6, 30));

        var relido = salvarEReler(lote);

        assertThat(relido.getStatus()).isEqualTo(StatusLote.FINALIZADO);
        assertThat(relido.getDataFinalizacao()).isEqualTo(LocalDate.of(2027, 6, 30));
    }

    @Test
    void gravaEReleOCodigoComoFoiDigitado() {
        var lote = novoLote();
        lote.setCodigo(" l-001 ");

        var relido = salvarEReler(lote);

        assertThat(relido.getCodigo()).isEqualTo(" l-001 ");
    }

    private Lote novoLote() {
        var empresa = new Empresa();
        empresa.setNome("Lohmann");
        empresas.save(empresa);

        var standard = new Standard();
        standard.setEmpresa(empresa);
        standard.setNome("Brown-Lite");
        standards.save(standard);

        var lote = new Lote();
        lote.setStandard(standard);
        lote.setCodigo("L-001");
        lote.setDataAlojamento(LocalDate.of(2026, 1, 5));
        lote.setQuantidadeInicial(1000);
        return lote;
    }

    private Lote salvarEReler(Lote lote) {
        lotes.save(lote);
        entityManager.flush();
        entityManager.clear();
        return lotes.findById(lote.getId()).orElseThrow();
    }

}
