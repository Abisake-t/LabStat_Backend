package com.scube.bx.backend.features.comparator.employee_class;

import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.scube.bx.backend.features.ui.UIService.unwrapUiFields;

@RestController
@RequestMapping("employee_class")
@Slf4j
@Validated
@RequiredArgsConstructor
public class EmployeeClassController {
    private final EmployeeClassQuoteService employeeClassQuoteService;
    private final EmployeeClassService employeeClassService;
    private final EmployeeClassQuoteMapper employeeClassQuoteMapper;
    private final EmployeeClassMapper employeeClassMapper;

    @GetMapping("/{employeeClassQuoteUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.EmployeeClass.GET)
    public EmployeeClassQuoteDTOWithUIFields get(@PathVariable UUID employeeClassQuoteUuid) {
        return employeeClassQuoteMapper.toDTOWithUIFields(employeeClassQuoteService.findByUuidOrThrow(employeeClassQuoteUuid));
    }

    @PostMapping("/unwrap-ui")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.EmployeeClass.UNWRAP)
    public EmployeeClassQuotePatchDTO unwrap(@RequestBody EmployeeClassQuotePatchDTO dto) {
        dto.setQuoteDetails(unwrapUiFields(dto.getQuoteDetails()));
        return dto;
    }

    @PatchMapping("/{employeeClassUuid}")
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.EmployeeClass.PATCH)
    public EmployeeClassDTO patch(@PathVariable UUID employeeClassUuid,
                         @RequestBody EmployeeClassPatchRequest request) {
        return employeeClassMapper.toEmployeeClassDTO(employeeClassService.update(employeeClassUuid, request));
    }

    @DeleteMapping("/{employeeClassUuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @RolesAllowed(Permissions.EmployeeClass.DELETE)
    public void delete(@PathVariable UUID employeeClassUuid) {
        employeeClassService.deleteByUuidForReal(employeeClassUuid);
    }
}
