package com.scube.bx.backend.features.ocr.textract;

import com.scube.ai.lib.ocr.aws.textract.TextractOCRService;
import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("textract")
@Slf4j
@RequiredArgsConstructor
@Validated
public class TextractController {
    private final TextractOCRService textractOCRService;

    @GetMapping(path = "result/{jobId}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Textract.GET_TEXTRACT_RESULT)
    public String getTextractResult(@PathVariable @NotEmpty String jobId) {
        return textractOCRService.getRawDocumentTextOutput(jobId);
    }
}
