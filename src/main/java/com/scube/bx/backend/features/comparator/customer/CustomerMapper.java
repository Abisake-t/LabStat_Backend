package com.scube.bx.backend.features.comparator.customer;

import com.scube.bx.backend.db.entity.Customer;
import com.scube.bx.backend.features.comparator.proposal.ProposalMapper;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses={ProposalMapper.class})
public interface CustomerMapper {
    CustomerDTO toDTO(Customer source);
    CustomerWithoutProposalsDTO toCustomerWithoutProposalsDTO(Customer source);
    List<CustomerDTO> toDTO(List<Customer> source);
    List<CustomerWithoutProposalsDTO> toCustomerWithoutProposalsDTO(List<Customer> source);
}