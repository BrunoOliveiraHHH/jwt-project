package com.example.integration.dto;

import java.util.List;

public class ImportDtos {

    /** Resultado de uma linha que falhou na importacao. */
    public record LinhaErro(int linha, String motivo) {}

    public record ImportResult(
            int total,
            int inseridos,
            int ignorados,
            List<LinhaErro> erros
    ) {}
}
