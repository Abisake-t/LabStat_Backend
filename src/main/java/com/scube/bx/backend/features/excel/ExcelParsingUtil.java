package com.scube.bx.backend.features.excel;

import lombok.SneakyThrows;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.scube.bx.backend.features.comparator.quote.JsonUtils.unflatten;
import static org.springframework.vault.support.JsonMapFlattener.flattenToStringMap;

public class ExcelParsingUtil {
    @SneakyThrows
    public static Map<String, Serializable> extractMappedFieldsFromSheet(
            Sheet sheet,
            Map<String, Serializable> mappings
    )  {
        Map<String, String> fieldCellMappings = flattenToStringMap(mappings);

        Map<String, Serializable> result = new HashMap<>();

        for (Map.Entry<String, String> entry : fieldCellMappings.entrySet()) {
            String fieldName = entry.getKey();
            String cellRef = entry.getValue().toUpperCase(); // e.g. "B24"

            CellReference ref = new CellReference(cellRef);
            Row row = sheet.getRow(ref.getRow());
            if (row == null) {
                result.put(fieldName, "");
                continue;
            }

            Cell cell = row.getCell(ref.getCol());
            if (cell == null) {
                result.put(fieldName, "");
                continue;
            }

            String cellValue = getCellValueAsString(cell);
            result.put(fieldName, cellValue);
        }

        Map<String, Serializable> unflattened = unflatten(result);
        return unflattened;
    }

    public static Map<String, Sheet> getSheetsAsMap(Workbook workbook) {
        return IntStream.range(0, workbook.getNumberOfSheets())
                .mapToObj(workbook::getSheetAt)
                .collect(Collectors.toMap(Sheet::getSheetName, sheet -> sheet));
    }

    public static List<Sheet> getSheets(Workbook workbook) {
        return IntStream.range(0, workbook.getNumberOfSheets())
                .mapToObj(workbook::getSheetAt)
                .toList();
    }

    private static String getCellValueAsString(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getDateCellValue().toString()
                    : String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    @SneakyThrows
    public static Workbook getWorkbook(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return WorkbookFactory.create(inputStream);
        }
    }


    public static List<Sheet> getWorkbookSheets(MultipartFile file) {
        return getSheets(getWorkbook(file));
    }

    @SneakyThrows
    public static List<String> getSheetNames(Workbook wb) {
        List<String> sheetNames = new ArrayList<>();

        for (int i = 0; i < wb.getNumberOfSheets(); i++) {
            sheetNames.add(wb.getSheetName(i));
        }

        return sheetNames;
    }
}
