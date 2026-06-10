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
 * Servico responsavel por importar usuarios a partir de um CSV (colunas:
 * {@code login, nome, email}, sendo {@code email} opcional) gravando os registros
 * DIRETO no banco compartilhado via {@link JdbcTemplate} (sem JPA e sem passar pelo
 * crud-service).
 *
 * <p>Cada usuario importado recebe uma senha padrao codificada em BCrypt
 * ({@code integration.default-senha}) e e vinculado a um perfil padrao
 * ({@code integration.default-perfil}). Logins ja existentes sao ignorados e contados
 * separadamente; erros por linha sao coletados sem interromper o processamento das
 * demais linhas. O resultado e consolidado em um {@link ImportResult}.
 */
@Service
public class CsvImportService {

    /** Acesso JDBC ao banco compartilhado, usado para todas as consultas e insercoes. */
    private final JdbcTemplate jdbc;
    /** Codificador BCrypt usado para gerar o hash da senha padrao dos usuarios importados. */
    private final PasswordEncoder passwordEncoder;

    /** Nome do perfil padrao atribuido a cada usuario importado (propriedade {@code integration.default-perfil}, ex.: {@code USER}). */
    @Value("${integration.default-perfil}")
    private String defaultPerfil;

    /** Senha padrao (em texto puro) atribuida a cada usuario importado antes de ser codificada em BCrypt (propriedade {@code integration.default-senha}, ex.: {@code mudar123}). */
    @Value("${integration.default-senha}")
    private String defaultSenha;

    /**
     * Cria o servico de importacao com as dependencias necessarias.
     *
     * @param jdbc            template JDBC para acesso ao banco compartilhado
     * @param passwordEncoder codificador BCrypt para a senha padrao dos usuarios
     */
    public CsvImportService(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Importa usuarios a partir do CSV enviado, gravando-os diretamente no banco.
     *
     * <p>Passo a passo do processamento:
     * <ol>
     *   <li>Resolve o id do perfil padrao ({@code defaultPerfil}) consultando a tabela
     *       {@code perfil}; falha caso o perfil nao exista.</li>
     *   <li>Gera uma unica vez o hash BCrypt da senha padrao ({@code defaultSenha}),
     *       reutilizado para todos os usuarios.</li>
     *   <li>Abre o CSV em UTF-8 e o parseia com commons-csv usando a primeira linha como
     *       cabecalho (cabecalho ignorado, valores aparados/trim, linhas vazias ignoradas).</li>
     *   <li>Para cada linha incrementa o {@code total} e calcula o numero da linha
     *       (+1 por causa do cabecalho), entao:
     *     <ul>
     *       <li>le {@code login}, {@code nome} e {@code email} (este ultimo opcional);</li>
     *       <li>se {@code login} ou {@code nome} estiverem ausentes/vazios, registra um
     *           erro de linha e segue;</li>
     *       <li>se o {@code login} ja existir, incrementa {@code ignorados} e segue;</li>
     *       <li>caso contrario, insere o usuario e vincula o perfil, incrementando
     *           {@code inseridos};</li>
     *       <li>qualquer excecao na linha e capturada e registrada como erro de linha,
     *           sem interromper as demais.</li>
     *     </ul>
     *   </li>
     *   <li>Retorna o resultado consolidado.</li>
     * </ol>
     *
     * <p>Todo o metodo executa em uma unica transacao ({@link Transactional}).
     *
     * @param file arquivo CSV multipart com as colunas {@code login,nome,email}
     * @return o resultado consolidado da importacao (total, inseridos, ignorados e erros)
     * @throws IllegalArgumentException se houver falha na leitura/parse do CSV
     * @throws IllegalStateException    se o perfil padrao configurado nao for encontrado
     */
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

    /**
     * Resolve o id do perfil padrao a partir do seu nome, consultando a tabela {@code perfil}.
     *
     * @param nome nome do perfil a localizar (ex.: {@code USER})
     * @return o id do perfil correspondente
     * @throws IllegalStateException se nenhum perfil com o nome informado for encontrado
     */
    private Long buscarPerfilId(String nome) {
        try {
            return jdbc.queryForObject("SELECT id FROM perfil WHERE nome = ?", Long.class, nome);
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalStateException("Perfil padrao nao encontrado: " + nome);
        }
    }

    /**
     * Verifica se ja existe um usuario com o login informado na tabela {@code usuario}.
     *
     * @param login login a ser verificado
     * @return {@code true} se ja existir ao menos um usuario com esse login; caso contrario {@code false}
     */
    private boolean loginExiste(String login) {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM usuario WHERE login = ?", Integer.class, login);
        return count != null && count > 0;
    }

    /**
     * Insere um novo usuario na tabela {@code usuario} (com {@code ativo = true} e
     * {@code criado_em = now()}) e recupera o id gerado via {@link KeyHolder}.
     *
     * <p>Caso o driver nao retorne a chave diretamente, ha um fallback que tenta obter o
     * id a partir do mapa de colunas geradas.
     *
     * @param login     login do usuario
     * @param senhaHash hash BCrypt da senha padrao
     * @param nome      nome do usuario
     * @param email     email do usuario (pode ser {@code null})
     * @return o id gerado para o usuario inserido
     * @throws IllegalStateException se nao for possivel obter o id do usuario inserido
     */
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

    /**
     * Vincula um usuario a um perfil inserindo o relacionamento na tabela {@code usuario_perfil}.
     *
     * @param usuarioId id do usuario recem-inserido
     * @param perfilId  id do perfil padrao a ser associado
     */
    private void vincularPerfil(Long usuarioId, Long perfilId) {
        jdbc.update("INSERT INTO usuario_perfil (usuario_id, perfil_id) VALUES (?, ?)",
                usuarioId, perfilId);
    }
}
