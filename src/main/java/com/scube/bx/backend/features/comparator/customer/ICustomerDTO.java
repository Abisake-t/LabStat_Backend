package com.scube.bx.backend.features.comparator.customer;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

public interface ICustomerDTO {
    Map<String, Serializable> getDetails();
    UUID getUuid();
    Boolean getDetailsConfirmed();
    Boolean getBackendRtqExtraction();
}
