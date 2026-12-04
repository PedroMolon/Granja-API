package com.pedromolon.granjaapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class EsquemaTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void existemExatamenteAsTabelasDoModelo() {
        var tabelas = jdbc.queryForList("""
                SELECT table_name FROM information_schema.tables
                WHERE table_schema = 'public' AND table_name LIKE 'tb\\_%'
                """, String.class);

        assertThat(tabelas).containsExactlyInAnyOrder(
                "tb_empresa", "tb_standard", "tb_metrica", "tb_lote", "tb_pesagem", "tb_mortalidade");
    }

}
