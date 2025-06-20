package com.scube.bx.backend.features.comparator.employee_class;

import java.io.Serializable;
import java.util.Map;

public interface IEmployeeClassDTO {
    String getName();
    Map<String, Serializable> getClassDetails();
}
