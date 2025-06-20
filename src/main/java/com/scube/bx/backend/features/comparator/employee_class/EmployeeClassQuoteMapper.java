package com.scube.bx.backend.features.comparator.employee_class;

import com.scube.bx.backend.db.entity.EmployeeClassQuote;
import com.scube.bx.backend.features.ui.UIService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UIService.class})
public interface EmployeeClassQuoteMapper {
    @Mapping(target = "order", source = "employeeClass.displayOrder")
    @Mapping(target = "name", source = "employeeClass.name")
    @Mapping(target = "friendly", source = "employeeClass.friendly")
    @Mapping(target = "quoteDetails", source = "formattedQuoteDetails", qualifiedByName = "mapEmployeeClassWithUIFields")
    EmployeeClassQuoteDTOWithUIFields toDTOWithUIFields(EmployeeClassQuote employeeClassQuote);
    List<EmployeeClassQuoteDTOWithUIFields> toDTOWithUIFields(List<EmployeeClassQuote> employeeClassQuotes);

    @Mapping(target = "order", source = "employeeClass.displayOrder")
    @Mapping(target = "name", source = "employeeClass.name")
    @Mapping(target = "friendly", source = "employeeClass.friendly")
    @Mapping(target = "quoteDetails", source = "formattedQuoteDetails")
    EmployeeClassQuoteDTO toDto(EmployeeClassQuote employeeClassQuote);
    List<EmployeeClassQuoteDTO> toDto(List<EmployeeClassQuote> employeeClassQuotes);
}