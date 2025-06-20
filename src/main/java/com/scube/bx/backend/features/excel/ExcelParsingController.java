package com.scube.bx.backend.features.excel;

import com.scube.bx.backend.features.permissions.Permissions;
import com.scube.lib.misc.annotations.validation.NoValidation;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.Map;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.getMap;
import static com.scube.bx.backend.features.excel.ExcelParsingUtil.extractMappedFieldsFromSheet;
import static com.scube.bx.backend.features.excel.ExcelParsingUtil.getWorkbookSheets;

@RestController
@RequestMapping("excel")
@Slf4j
@Validated
@RequiredArgsConstructor
public class ExcelParsingController {
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, path="map")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Excel.MAP)
    public Map<String, Serializable> map(@RequestPart MultipartFile rtqFile,
                            @RequestPart @NoValidation String mappingsStr,
                            @RequestPart @NoValidation String sheetName) {
        Map<String, Serializable> mappings = getMap(mappingsStr);

        Sheet sheet = getWorkbookSheets(rtqFile).stream()
                .filter(s -> s.getSheetName().equalsIgnoreCase(sheetName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Sheet not found: " + sheetName));

        return extractMappedFieldsFromSheet(sheet, mappings);
    }
}
