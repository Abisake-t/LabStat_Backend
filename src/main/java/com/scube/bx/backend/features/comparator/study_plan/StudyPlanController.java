package com.scube.bx.backend.features.comparator.study_plan;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("study_plan")
@Slf4j
@Validated
@RequiredArgsConstructor
public class StudyPlanController {
    private final StudyPlanService studyPlanService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, value="/{studyUuid}/add-studyPlan")
    public ResponseEntity<String> create(
            @PathVariable("studyUuid") UUID studyUuid,
            @RequestParam(value = "file", required = true) MultipartFile file) {

        studyPlanService.handleStudyPlanUpload(studyUuid, file);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("File upload accepted. OCR process started.");
    }
}
