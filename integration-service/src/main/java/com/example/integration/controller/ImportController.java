package com.example.integration.controller;

import com.example.integration.dto.ImportDtos.ImportResult;
import com.example.integration.service.CsvImportService;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/integration/import")
public class ImportController {

    private final CsvImportService service;

    public ImportController(CsvImportService service) {
        this.service = service;
    }

    @PostMapping(value = "/usuarios", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ImportResult importarUsuarios(@RequestParam("file") MultipartFile file) {
        return service.importarUsuarios(file);
    }
}
