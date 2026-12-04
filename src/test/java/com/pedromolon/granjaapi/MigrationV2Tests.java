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
class MigrationV2Tests {

    private static final LocalDate ALOJAMENTO = LocalDate.of(2026, 1, 5);

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void criaAsTabelasAteAV2() {
        var tabelas = jdbc.queryForList("""
                SELECT table_name FROM information_schema.tables
                WHERE table_schema = 'public' AND table_name LIKE 'tb\\_%'
                """, String.class);

        assertThat(tabelas).containsExactlyInAnyOrder("tb_empresa", "tb_standard", "tb_metrica", "tb_lote");
    }

    @Test
    void loteAceitaSomenteOsCamposObrigatorios() {
        jdbc.update("""
                INSERT INTO tb_lote (standard_id, codigo, data_alojamento, quantidade_inicial)
                VALUES (?, 'L-001', ?, 1000)
                """, inserirStandard(), ALOJAMENTO);

        var lote = jdbc.queryForMap("SELECT * FROM tb_lote WHERE codigo = 'L-001'");
        assertThat(lote)
                .containsEntry("status", "ATIVO")
                .containsEntry("data_finalizacao", null)
                .containsEntry("galpao", null)
                .containsEntry("origem", null);
    }

    @Test
    void rejeitaQuantidadeInicialZero() {
        Long standardId = inserirStandard();

        assertViolacao(() -> inserirLote(standardId, "L-001", 0, "ATIVO", null),
                "tb_lote_quantidade_inicial_check");
    }

    @Test
    void rejeitaCodigoDuplicadoIgnorandoMaiusculasEEspacosNasPontas() {
        Long standardId = inserirStandard();
        inserirLote(standardId, "L-001", 1000, "ATIVO", null);

        assertViolacao(() -> inserirLote(standardId, " l-001 ", 500, "ATIVO", null), "ux_lote_codigo");
    }

    @Test
    void aceitaCodigosDiferentes() {
        Long standardId = inserirStandard();

        inserirLote(standardId, "L-001", 1000, "ATIVO", null);
        inserirLote(standardId, "L-002", 1000, "ATIVO", null);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM tb_lote", Integer.class)).isEqualTo(2);
    }

    @Test
    void rejeitaCodigoVazio() {
        Long standardId = inserirStandard();

        assertViolacao(() -> inserirLote(standardId, "", 1000, "ATIVO", null), "ck_lote_codigo_nao_vazio");
    }

    @Test
    void rejeitaCodigoSomenteComEspacos() {
        Long standardId = inserirStandard();

        assertViolacao(() -> inserirLote(standardId, "   ", 1000, "ATIVO", null), "ck_lote_codigo_nao_vazio");
    }

    @Test
    void rejeitaStatusInvalido() {
        Long standardId = inserirStandard();

        assertViolacao(() -> inserirLote(standardId, "L-001", 1000, "CANCELADO", null), "tb_lote_status_check");
    }

    @Test
    void rejeitaFinalizadoSemDataDeFinalizacao() {
        Long standardId = inserirStandard();

        assertViolacao(() -> inserirLote(standardId, "L-001", 1000, "FINALIZADO", null),
                "ck_lote_finalizacao_coerente");
    }

    @Test
    void rejeitaAtivoComDataDeFinalizacao() {
        Long standardId = inserirStandard();

        assertViolacao(() -> inserirLote(standardId, "L-001", 1000, "ATIVO", ALOJAMENTO.plusWeeks(10)),
                "ck_lote_finalizacao_coerente");
    }

    @Test
    void rejeitaFinalizacaoAnteriorAoAlojamento() {
        Long standardId = inserirStandard();

        assertViolacao(() -> inserirLote(standardId, "L-001", 1000, "FINALIZADO", ALOJAMENTO.minusDays(1)),
                "ck_lote_finalizacao_apos_alojamento");
    }

    @Test
    void rejeitaStandardInexistente() {
        assertViolacao(() -> inserirLote(-1L, "L-001", 1000, "ATIVO", null), "tb_lote_standard_id_fkey");
    }

    @Test
    void aceitaFinalizacaoNoDiaDoAlojamento() {
        inserirLote(inserirStandard(), "L-001", 1000, "FINALIZADO", ALOJAMENTO);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM tb_lote WHERE codigo = 'L-001'", Integer.class))
                .isOne();
    }

    @Test
    void naoApagaStandardQueTemLote() {
        Long standardId = inserirStandard();
        inserirLote(standardId, "L-001", 1000, "ATIVO", null);

        assertViolacao(() -> jdbc.update("DELETE FROM tb_standard WHERE id = ?", standardId),
                "tb_lote_standard_id_fkey");
    }

    private Long inserirStandard() {
        Long empresaId = jdbc.queryForObject("INSERT INTO tb_empresa (nome) VALUES ('Lohmann') RETURNING id",
                Long.class);
        return jdbc.queryForObject("INSERT INTO tb_standard (empresa_id, nome) VALUES (?, 'Brown-Lite') RETURNING id",
                Long.class, empresaId);
    }

    private void inserirLote(Long standardId, String codigo, int quantidade, String status, LocalDate finalizacao) {
        jdbc.update("""
                INSERT INTO tb_lote (standard_id, codigo, data_alojamento, quantidade_inicial, status, data_finalizacao)
                VALUES (?, ?, ?, ?, ?, ?)
                """, standardId, codigo, ALOJAMENTO, quantidade, status, finalizacao);
    }

    private void assertViolacao(Runnable instrucao, String constraint) {
        assertThatThrownBy(instrucao::run)
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining(constraint);
    }
}
