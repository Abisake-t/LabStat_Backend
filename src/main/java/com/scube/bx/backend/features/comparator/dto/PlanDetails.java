package com.scube.bx.backend.features.comparator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlanDetails implements Serializable {
    private LifeInsuranceADAD lifeInsuranceADAD = new LifeInsuranceADAD();
    private DependentLife dependentLife = new DependentLife();
    private ShortTermDisability shortTermDisability = new ShortTermDisability();
    private LongTermDisability longTermDisability = new LongTermDisability();
    private ExtendedHealth extendedHealth = new ExtendedHealth();
    private PrescriptionDrugs prescriptionDrugs = new PrescriptionDrugs();
    private Dental dental = new Dental();
    private CriticalIllness criticalIllness = new CriticalIllness();
    private EmployeeAssistance employeeAssistance = new EmployeeAssistance();
    private HealthSpendingAccount healthSpendingAccount = new HealthSpendingAccount();

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LifeInsuranceADAD {
        private boolean show = false;
        private String coverageLI = "";
        private String ageReduction = "";
        private String terminationAgeLife = "";
        private String terminationAgeADAD = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DependentLife {
        private boolean show = false;
        private String spouse = "";
        private String child = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ShortTermDisability {
        private boolean show = false;
        private String elimination = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LongTermDisability {
        private boolean show = false;
        private String coverageLTD = "";
        private String eliminationPeriod = "";
        private String benefitPeriod = "";
        private String benefitMaximumLTD = "";
        private String definitionOfDisability = "";
        private String taxable = "";
        private String quoteToNEMOrMax = "";
        private String terminationAgeLTD = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExtendedHealth {
        private boolean show = false;
        private String annualDeductibleEHC = "";
        private String coInsuranceEHC = "";
        private String paramedicalMaximum = "";
        private String psychologistOrSpeechTherapist = "";
        private String visionCare = "";
        private String eyeExams = "";
        private String privateDutyNursingMaximum = "";
        private String semiPrivateHospital = "";
        private String hearingAids = "";
        private String outOfCountryTravel = "";
        private String terminationAgeEHC = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PrescriptionDrugs {
        private boolean show = false;
        private String drugDeductible = "";
        private String prescriptionDrugCoInsurance = "";
        private String prescriptionMaximum = "";
        private String prescriptionDrugType = "";
        private String prescriptionPayDirectDrugCard = "";
        private String reimbursement = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Dental {
        private boolean show = false;
        private String annualDeductibleDental = "";
        private String basicCoInsurance = "";
        private String majorCoInsurance = "";
        private String orthodonticCoInsurance = "";
        private String basicDentalMaximum = "";
        private String majorDentalMaximum = "";
        private String basicAndMajorDentalMaximum = "";
        private String orthodonticLifetimeMaximum = "";
        private String dentalRecall = "";
        private String terminationAgeDental = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CriticalIllness {
        private boolean show = false;
        private String amountCI = "";
        private String coverageCI = "";
        private String terminationAgeCI = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EmployeeAssistance {
        private boolean show = false;
        private String coverageEA = "";
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class HealthSpendingAccount {
        private boolean show = false;
        private String coverageHSA = "";
    }
}
