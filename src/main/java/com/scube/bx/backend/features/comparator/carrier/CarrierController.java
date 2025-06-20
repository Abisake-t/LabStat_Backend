package com.scube.bx.backend.features.comparator.carrier;

import com.scube.bx.backend.features.permissions.Permissions;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("carrier")
@Slf4j
@Validated
@RequiredArgsConstructor
public class CarrierController {
    private final CarrierService carrierService;
    private final CarrierMapper carrierMapper;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @RolesAllowed(Permissions.Carrier.EXPORT_CARRIERS)
    public List<CarrierDTO> exportCarriers() {
        return carrierMapper.toCarrierDTOList(carrierService.findAll());
    }

    @GetMapping("/{carrierUuid}")
    @RolesAllowed(Permissions.Carrier.GET_CARRIER_BY_UUID)
    public CarrierDTO getCarrierByUuid(@PathVariable UUID carrierUuid) {
        return carrierMapper.toCarrierDTO(carrierService.findByUuidOrThrow(carrierUuid));
    }

    @GetMapping("/{carrierName}/name")
    @RolesAllowed(Permissions.Carrier.GET_CARRIER_BY_NAME)
    public CarrierDTO getCarrierByName(@NotEmpty @PathVariable String carrierName) {
        return carrierMapper.toCarrierDTO(carrierService.findByNameOrThrow(carrierName));
    }

    @PostMapping
    @RolesAllowed(Permissions.Carrier.CREATE_CARRIER)
    public CarrierDTO createCarrier(@Valid @RequestBody CreateCarrierDTO dto) {
        return carrierMapper.toCarrierDTO(carrierService.create(dto));
    }

    @PostMapping("import")
    @RolesAllowed(Permissions.Carrier.IMPORT_CARRIERS)
    public List<CarrierDTO> importCarriers(@Valid @RequestBody List<CreateCarrierDTO> dtos) {
        return carrierMapper.toCarrierDTOList(carrierService.importCarriers(carrierMapper.toCarrierListFromCreateDTO(dtos)));
    }

    @PutMapping
    @RolesAllowed(Permissions.Carrier.PUT_CARRIER)
    public CarrierDTO putCarrier(@RequestBody UpdateCarrierDTO dto) {
        return carrierMapper.toCarrierDTO(carrierService.put(dto));
    }

    @DeleteMapping("/{carrierUuid}")
    @RolesAllowed(Permissions.Carrier.DELETE_CARRIER)
    public void deleteCarrier(@PathVariable UUID carrierUuid) {
        carrierService.deleteByUuid(carrierUuid);
    }
}