package com.separ.roster;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
public class RosterTemplateController {

    private static final MediaType XLSX_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final RosterTemplateGenerator templateGenerator;

    public RosterTemplateController(RosterTemplateGenerator templateGenerator) {
        this.templateGenerator = templateGenerator;
    }

    @GetMapping("/api/roster/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] template = templateGenerator.generate();

        return ResponseEntity.ok()
                .contentType(XLSX_MEDIA_TYPE)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("separ-roster-template.xlsx", StandardCharsets.UTF_8)
                                .build()
                                .toString()
                )
                .body(template);
    }
}