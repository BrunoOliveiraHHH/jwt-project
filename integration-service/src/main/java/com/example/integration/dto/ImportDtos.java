package com.example.integration.dto;

import java.util.List;

/**
 * Agrupador de DTOs (records) usados pelo fluxo de importacao de usuarios via CSV.
 *
 * <p>Centraliza os tipos de transferencia de dados expostos pelo endpoint de importacao,
 * representando tanto o erro de uma linha individual quanto o resultado consolidado da
 * operacao.
 */
public class ImportDtos {

    /**
     * Resultado de uma linha que falhou na importacao.
     *
     * @param linha  numero da linha do CSV onde o erro ocorreu (considerando o cabecalho)
     * @param motivo descricao do motivo da falha (ex.: campos obrigatorios ausentes ou
     *               mensagem da excecao capturada)
     */
    public record LinhaErro(int linha, String motivo) {}

    /**
     * Resultado consolidado de uma importacao de usuarios a partir de um CSV.
     *
     * @param total      quantidade total de linhas de dados processadas (exclui o cabecalho)
     * @param inseridos  quantidade de usuarios efetivamente inseridos no banco
     * @param ignorados  quantidade de linhas ignoradas por ja existir um login igual
     * @param erros      lista de erros por linha que impediram a insercao do registro
     */
    public record ImportResult(
            int total,
            int inseridos,
            int ignorados,
            List<LinhaErro> erros
    ) {}
}
