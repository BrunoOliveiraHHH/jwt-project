package com.example.integration.controller;

import com.example.integration.dto.ImportDtos.ImportResult;
import com.example.integration.service.CsvImportService;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controller REST que expoe o endpoint de importacao de usuarios via CSV.
 *
 * <p>Mapeado sob {@code /integration/import}, delega o processamento ao
 * {@link CsvImportService}. O acesso e protegido: o JWT deve ser valido (resource
 * server) e o usuario precisa possuir a role {@code ADMIN}.
 */
@RestController
@RequestMapping("/integration/import")
public class ImportController {

    /** Servico que executa a importacao dos usuarios a partir do CSV. */
    private final CsvImportService service;

    /**
     * Cria o controller com o servico de importacao.
     *
     * @param service servico responsavel pela importacao de usuarios via CSV
     */
    public ImportController(CsvImportService service) {
        this.service = service;
    }

    /**
     * Importa usuarios a partir de um arquivo CSV enviado via multipart.
     *
     * <p>Endpoint {@code POST /integration/import/usuarios}; requer a role {@code ADMIN}.
     *
     * @param file arquivo CSV multipart com as colunas {@code login,nome,email}
     * @return o resultado consolidado da importacao (total, inseridos, ignorados e erros)
     */
    @PostMapping(value = "/usuarios", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ImportResult importarUsuarios(@RequestParam("file") MultipartFile file) {
        return service.importarUsuarios(file);
    }
}
