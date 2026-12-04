package com.pedromolon.granjaapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class MigrationV3Tests {

    private static final LocalDate DATA = LocalDate.of(2026, 2, 2);

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void pesagemAceitaSomenteOsCamposObrigatorios() {
        Long loteId = inserirLote();

        inserirPesagem(loteId, 360, null);

        assertThat(jdbc.queryForMap("SELECT * FROM tb_pesagem WHERE lote_id = ?", loteId))
                .containsEntry("tamanho_amostra", null)
                .containsEntry("observacao", null);
    }

    @Test
    void aceitaDuasPesagensDoMesmoLoteNaMesmaData() {
        Long loteId = inserirLote();

        inserirPesagem(loteId, 360, null);
        inserirPesagem(loteId, 362, 50);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM tb_pesagem WHERE lote_id = ?",
                Integer.class, loteId)).isEqualTo(2);
    }

    @Test
    void rejeitaPesoZero() {
        Long loteId = inserirLote();

        assertViolacao(() -> inserirPesagem(loteId, 0, null), "tb_pesagem_peso_medio_g_check");
    }

    @Test
    void rejeitaPesoNegativo() {
        Long loteId = inserirLote();

        assertViolacao(() -> inserirPesagem(loteId, -1, null), "tb_pesagem_peso_medio_g_check");
    }

    @Test
    void rejeitaAmostraZero() {
        Long loteId = inserirLote();

        assertViolacao(() -> inserirPesagem(loteId, 360, 0), "tb_pesagem_tamanho_amostra_check");
    }

    @Test
    void rejeitaPesagemDeLoteInexistente() {
        assertViolacao(() -> inserirPesagem(-1L, 360, null), "tb_pesagem_lote_id_fkey");
    }

    @Test
    void rejeitaMortalidadeComQuantidadeZero() {
        Long loteId = inserirLote();

        assertViolacao(() -> inserirMortalidade(loteId, 0), "tb_mortalidade_quantidade_check");
    }

    @Test
    void rejeitaMortalidadeDeLoteInexistente() {
        assertViolacao(() -> inserirMortalidade(-1L, 3), "tb_mortalidade_lote_id_fkey");
    }

    @Test
    void naoApagaLoteQueTemPesagem() {
        Long loteId = inserirLote();
        inserirPesagem(loteId, 360, null);

        assertViolacao(() -> apagarLote(loteId), "tb_pesagem_lote_id_fkey");
    }

    @Test
    void naoApagaLoteQueTemMortalidade() {
        Long loteId = inserirLote();
        inserirMortalidade(loteId, 3);

        assertViolacao(() -> apagarLote(loteId), "tb_mortalidade_lote_id_fkey");
    }

    @Test
    void criaOsIndicesPorLoteEData() {
        var indices = jdbc.queryForList(
                "SELECT indexname FROM pg_indexes WHERE schemaname = 'public'", String.class);

        assertThat(indices).contains("ix_pesagem_lote_data", "ix_mortalidade_lote_data");
    }

    private Long inserirLote() {
        Long empresaId = jdbc.queryForObject("INSERT INTO tb_empresa (nome) VALUES ('Lohmann') RETURNING id",
                Long.class);
        Long standardId = jdbc.queryForObject(
                "INSERT INTO tb_standard (empresa_id, nome) VALUES (?, 'Brown-Lite') RETURNING id",
                Long.class, empresaId);
        return jdbc.queryForObject("""
                INSERT INTO tb_lote (standard_id, codigo, data_alojamento, quantidade_inicial)
                VALUES (?, 'L-001', ?, 1000) RETURNING id
                """, Long.class, standardId, LocalDate.of(2026, 1, 5));
    }

    private void inserirPesagem(Long loteId, int peso, Integer amostra) {
        jdbc.update("INSERT INTO tb_pesagem (lote_id, data, peso_medio_g, tamanho_amostra) VALUES (?, ?, ?, ?)",
                loteId, DATA, peso, amostra);
    }

    private void inserirMortalidade(Long loteId, int quantidade) {
        jdbc.update("INSERT INTO tb_mortalidade (lote_id, data, quantidade) VALUES (?, ?, ?)",
                loteId, DATA, quantidade);
    }

    private void apagarLote(Long loteId) {
        jdbc.update("DELETE FROM tb_lote WHERE id = ?", loteId);
    }

    private void assertViolacao(Runnable instrucao, String constraint) {
        assertThatThrownBy(instrucao::run)
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining(constraint);
    }
}
