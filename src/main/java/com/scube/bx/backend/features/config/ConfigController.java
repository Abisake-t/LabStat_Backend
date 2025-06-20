package com.scube.bx.backend.features.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("config")
@Slf4j
@Validated
@RequiredArgsConstructor
public class ConfigController {
    private final ConfigService configService;
    private final ConfigMapper configMapper;
    private final ObjectMapper objectMapper;

    @GetMapping("export")
    @SneakyThrows
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Config.EXPORT_CONFIG)
    public ResponseEntity<byte[]> exportConfig() {
        String json = objectMapper.writeValueAsString(configMapper.toDTO(configService.getConfig()));

        byte[] fileContent = json.getBytes(StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=brokerXpress-config.json");
        headers.set(HttpHeaders.CONTENT_TYPE, "application/json");
        headers.setContentLength(fileContent.length);

        return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
    }

    @PutMapping(value = "import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @SneakyThrows
    @RolesAllowed(Permissions.Config.IMPORT_CONFIG)
    public ConfigAggregateDTO importConfig(@RequestParam("file") MultipartFile file) {
        String json = new String(file.getBytes(), StandardCharsets.UTF_8);

        PutConfigAggregateDTO config = objectMapper.readValue(json, PutConfigAggregateDTO.class);

        return configMapper.toDTO(configService.importConfig(config));
    }
}
