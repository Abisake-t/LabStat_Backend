package com.scube.bx.backend.features.comparator.rtq;

import com.scube.bx.backend.features.comparator.carrier.CarrierDTONoPrompts;
import com.scube.bx.backend.features.comparator.carrier.CarrierService;
import com.scube.bx.backend.features.comparator.customer.CustomerDetails;
import com.scube.bx.backend.features.comparator.proposal.ProposalDetails;
import com.scube.config_utils.json_storage.utils.JsonStorageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.*;
import static com.scube.bx.backend.features.excel.ExcelParsingUtil.extractMappedFieldsFromSheet;
import static com.scube.bx.backend.features.excel.ExcelParsingUtil.getWorkbookSheets;
import static com.scube.bx.backend.features.validation.ComparatorValidationUtil.validateWithBeans;

@Slf4j
@Service
@RequiredArgsConstructor
public class RTQService {
    private final CarrierService carrierService;

    public RTQData extractRtqData(MultipartFile rtqFile) {
        List<Sheet> sheets = getWorkbookSheets(rtqFile);

        if  (sheets == null || sheets.isEmpty()) {
            throw new IllegalArgumentException("No sheets found");
        }

        var rtqMappings = getMap(JsonStorageUtils.get(Map.of("rtq", "mappings")).orElseThrow());

        var first = sheets.stream()
                .filter(sheet -> sheet.getSheetName().toUpperCase().startsWith("RTQ"))
                .findFirst();

        Map<String, Serializable> rtqSheet = first
                .map(sheet -> extractMappedFieldsFromSheet(sheet, rtqMappings))
                .orElseThrow(() -> new IllegalArgumentException("Atleast one RTQ sheet is required"));

        List<SheetData> sheetData = sheets.stream()
                .filter(sheet -> sheet.getSheetName().toUpperCase().startsWith("RTQ")
                        || sheet.getSheetName().toUpperCase().startsWith("ALT"))
                .map(sheet -> new SheetData(
                        sheet.getSheetName(),
                        extractMappedFieldsFromSheet(sheet, rtqMappings)
                ))
                .toList();

        CustomerDetails customerDetails = convertValue(rtqSheet.get("customerDetails"), CustomerDetails.class);
        ProposalDetails proposalDetails  = convertValue(rtqSheet.get("proposalDetails"), ProposalDetails.class);
        proposalDetails.convertCarriersToCamelCase();

        validateWithBeans(customerDetails);
        validateWithBeans(proposalDetails);

        //get carriers from all sheets
        var suggestedCarrierNames = sheetData.stream()
                .flatMap(sheet -> {
                    var carriers = (Map<String, Serializable>) (Map<?, ?>) sheet.data().get("carriers");
                    return carriers.entrySet().stream()
                            .filter(carrier -> "Yes".equals(carrier.getValue()))
                            .map(e -> toCamelCase(e.getKey()));
                })
                .distinct()
                .toList();

        List<CarrierDTONoPrompts> suggestedCarriers = carrierService.getSuggestedCarriers(suggestedCarrierNames);

        return new RTQData(sheetData, rtqMappings, customerDetails, proposalDetails, suggestedCarriers);
    }
}
