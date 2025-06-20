package com.scube.bx.backend.features.comparator.rtq;

import com.scube.bx.backend.features.comparator.carrier.CarrierDTONoPrompts;
import com.scube.bx.backend.features.comparator.customer.CustomerDetails;
import com.scube.bx.backend.features.comparator.proposal.ProposalDetails;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public record RTQData(List<SheetData> sheetData, Map<String, Serializable> rtqMappings, CustomerDetails customerDetails, ProposalDetails proposalDetails, List<CarrierDTONoPrompts> suggestedCarriers) {
}
