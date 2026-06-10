package com.example.integration.service;

import com.example.integration.dto.ImportDtos.ImportResult;
import com.example.integration.dto.ImportDtos.LinhaErro;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

/**
 * Importa usuarios a partir de um CSV (colunas: login, nome, email) gravando
 * DIRETO no banco compartilhado via JdbcTemplate. Logins ja existentes sao ignorados.
 */
@Service
public class CsvImportService {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    @Value("${integration.default-perfil}")
    private String defaultPerfil;

    @Value("${integration.default-senha}")
    private String defaultSenha;

    public CsvImportService(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ImportResult importarUsuarios(MultipartFile file) {
        Long perfilId = buscarPerfilId(defaultPerfil);
        String senhaHash = passwordEncoder.encode(defaultSenha);

        int total = 0, inseridos = 0, ignorados = 0;
        List<LinhaErro> erros = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader().setSkipHeaderRecord(true).setTrim(true)
                     .setIgnoreEmptyLines(true).build().parse(reader)) {

            for (CSVRecord rec : parser) {
                total++;
                int linhaNum = (int) rec.getRecordNumber() + 1; // +1 por causa do header
                try {
                    String login = rec.get("login");
                    String nome = rec.get("nome");
                    String email = rec.isMapped("email") ? rec.get("email") : null;

                    if (login == null || login.isBlank() || nome == null || nome.isBlank()) {
                        erros.add(new LinhaErro(linhaNum, "login e nome sao obrigatorios"));
                        continue;
                    }
                    if (loginExiste(login)) {
                        ignorados++;
                        continue;
                    }
                    Long usuarioId = inserirUsuario(login, senhaHash, nome, email);
                    vincularPerfil(usuarioId, perfilId);
                    inseridos++;
                } catch (Exception e) {
                    erros.add(new LinhaErro(linhaNum, e.getMessage()));
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Falha ao ler CSV: " + e.getMessage(), e);
        }

        return new ImportResult(total, inseridos, ignorados, erros);
    }

    private Long buscarPerfilId(String nome) {
        try {
            return jdbc.queryForObject("SELECT id FROM perfil WHERE nome = ?", Long.class, nome);
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalStateException("Perfil padrao nao encontrado: " + nome);
        }
    }

    private boolean loginExiste(String login) {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM usuario WHERE login = ?", Integer.class, login);
        return count != null && count > 0;
    }

    private Long inserirUsuario(String login, String senhaHash, String nome, String email) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO usuario (login, senha, nome, email, ativo, criado_em) " +
                            "VALUES (?, ?, ?, ?, true, now())",
                    new String[]{"id"});
            ps.setString(1, login);
            ps.setString(2, senhaHash);
            ps.setString(3, nome);
            ps.setString(4, email);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            // fallback: alguns drivers retornam o mapa de colunas
            Object id = keyHolder.getKeys() != null ? keyHolder.getKeys().get("id") : null;
            if (id instanceof Number n) {
                return n.longValue();
            }
            throw new IllegalStateException("Nao foi possivel obter o id do usuario inserido");
        }
        return key.longValue();
    }

    private void vincularPerfil(Long usuarioId, Long perfilId) {
        jdbc.update("INSERT INTO usuario_perfil (usuario_id, perfil_id) VALUES (?, ?)",
                usuarioId, perfilId);
    }
}
