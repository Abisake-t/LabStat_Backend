package com.scube.bx.backend.features.comparator.proposal;

import com.scube.bx.backend.db.entity.Customer;
import com.scube.bx.backend.db.entity.Proposal;
import com.scube.bx.backend.features.comparator.customer.CustomerMapper;
import com.scube.bx.backend.features.comparator.plan.PlanMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses={PlanMapper.class, CustomerMapper.class, ProposalQualifier.class})
public interface ProposalMapper {
    @Mapping(target = "proposalId", source = "source", qualifiedByName = "toProposalId")
    @Mapping(target = "proposalDetails", expression = "java(source.getProposalDetailsAsObject())")
    @Mapping(target = "suggestedCarriers", expression = "java(source.getSuggestCarriersAsObject())")
    ProposalDTO toProposalDTO(Proposal source);
    List<ProposalDTO> toProposalDTO(List<Proposal> source);

    @Mapping(target = "proposalId", source = "source", qualifiedByName = "toProposalId")
    @Mapping(target = "proposalDetails", expression = "java(source.getProposalDetailsAsObject())")
    @Mapping(target = "suggestedCarriers", expression = "java(source.getSuggestCarriersAsObject())")
    ProposalDTOV2 toProposalDTOV2(Proposal source);
    List<ProposalDTOV2> toProposalDTOV2(List<Proposal> source);

    ProposalDTO.CustomerDTO toDTO(Customer source);
    List<ProposalDTO.CustomerDTO> toDTO(List<Customer> source);
}