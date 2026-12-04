package com.pedromolon.granjaapi;

import com.pedromolon.granjaapi.empresa.Empresa;
import com.pedromolon.granjaapi.empresa.EmpresaRepository;
import com.pedromolon.granjaapi.lote.Lote;
import com.pedromolon.granjaapi.lote.LoteRepository;
import com.pedromolon.granjaapi.mortalidade.Mortalidade;
import com.pedromolon.granjaapi.mortalidade.MortalidadeRepository;
import com.pedromolon.granjaapi.pesagem.Pesagem;
import com.pedromolon.granjaapi.pesagem.PesagemRepository;
import com.pedromolon.granjaapi.standard.Standard;
import com.pedromolon.granjaapi.standard.StandardRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ModeloPesagemMortalidadePersistenceTests {

    @Autowired
    private EmpresaRepository empresas;

    @Autowired
    private StandardRepository standards;

    @Autowired
    private LoteRepository lotes;

    @Autowired
    private PesagemRepository pesagens;

    @Autowired
    private MortalidadeRepository mortalidades;

    @Autowired
    private EntityManager entityManager;

    @Test
    void salvaERelePesagensEMortalidadeDoLoteEmOrdemDeData() {
        var lote = salvarLote();
        salvarPesagem(lote, LocalDate.of(2026, 2, 9), "450.50", 50);
        salvarPesagem(lote, LocalDate.of(2026, 2, 2), "360", null);

        var mortalidade = new Mortalidade();
        mortalidade.setLote(lote);
        mortalidade.setData(LocalDate.of(2026, 2, 3));
        mortalidade.setQuantidade(4);
        mortalidade.setMotivo("calor");
        mortalidades.save(mortalidade);

        entityManager.flush();
        entityManager.clear();

        var relidas = pesagens.findByLoteIdOrderByData(lote.getId());
        assertThat(relidas).extracting(Pesagem::getData)
                .containsExactly(LocalDate.of(2026, 2, 2), LocalDate.of(2026, 2, 9));
        assertThat(relidas.get(0).getPesoMedioG()).isEqualByComparingTo("360");
        assertThat(relidas.get(0).getTamanhoAmostra()).isNull();
        assertThat(relidas.get(0).getObservacao()).isNull();
        assertThat(relidas.get(1).getPesoMedioG()).isEqualByComparingTo("450.50");
        assertThat(relidas.get(1).getTamanhoAmostra()).isEqualTo(50);
        assertThat(relidas.get(1).getLote().getCodigo()).isEqualTo("L-001");

        assertThat(mortalidades.findByLoteIdOrderByData(lote.getId())).singleElement().satisfies(relida -> {
            assertThat(relida.getData()).isEqualTo(LocalDate.of(2026, 2, 3));
            assertThat(relida.getQuantidade()).isEqualTo(4);
            assertThat(relida.getMotivo()).isEqualTo("calor");
        });
    }

    private Lote salvarLote() {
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
        return lotes.save(lote);
    }

    private void salvarPesagem(Lote lote, LocalDate data, String peso, Integer amostra) {
        var pesagem = new Pesagem();
        pesagem.setLote(lote);
        pesagem.setData(data);
        pesagem.setPesoMedioG(new BigDecimal(peso));
        pesagem.setTamanhoAmostra(amostra);
        pesagens.save(pesagem);
    }

}
