package com.scube.bx.backend.features.comparator.plan;

import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.carrier.CarrierDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlanStatusDTO {
    private String name;
    private String friendly;
    private String uuid;
    private List<QuoteStatusDTO> quotes;

    public boolean isComplete() {
        return quotes.stream().allMatch(QuoteStatusDTO::isComplete);
    };

    public Plan.Status getStatus() {
        if (isComplete()) {
            return Plan.Status.COMPLETE;
        }
        return Plan.Status.IN_PROGRESS;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class QuoteStatusDTO {
        private CarrierDTO carrier;
        private String status;
        private String uuid;

        public boolean isComplete() {
            return Quote.Status.valueOf(status) == Quote.Status.INFERENCE_COMPLETE;
        };
    }

    public interface PlanProjection {
        String getName();
        String getFriendly();
        UUID getUuid();
        Long getId();
    }

    public interface QuoteProjection {
        UUID getUuid();
        String getCarrierName();
        String getCarrierDescription();
        String getCarrierUuid();
        String getStatus();
    }
}
