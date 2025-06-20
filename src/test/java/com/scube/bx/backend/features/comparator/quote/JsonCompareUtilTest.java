package com.scube.bx.backend.features.comparator.quote;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.scube.bx.backend.features.comparator.quote.JsonCompareUtil.compareJsonFields;
import static com.scube.bx.backend.features.comparator.quote.JsonCompareUtil.filterOutMatchingFields;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Slf4j
public class JsonCompareUtilTest {

    @Test
    public void simpleTestCompareJsonFields() throws JsonProcessingException {
        // Test data
        String json1 = "{\"field1\": \"A\", \"field2\": \"B\", \"field3\": 123}";
        String json2 = "{\"field1\": \"A\", \"field2\": \"C\", \"field3\": 123}";
        String json3 = "{\"field1\": \"B\", \"field2\": \"B\", \"field3\": 456}";

        // Prepare input data
        List<JsonNode> jsonNodes = new ArrayList<>();
        jsonNodes.add(objectMapper.readTree(json1));
        jsonNodes.add(objectMapper.readTree(json2));
        jsonNodes.add(objectMapper.readTree(json3));

        // Call the method under test
        Map<String, Map<String, Double>> result = compareJsonFields(jsonNodes);

        // Expected output
        Map<String, Map<String, Double>> expected = new HashMap<>();
        expected.put("field1", Map.of("A", 66.66666666666666, "B", 33.33333333333333));
        expected.put("field2", Map.of("B", 66.66666666666666, "C", 33.33333333333333));
        expected.put("field3", Map.of("123", 66.66666666666666, "456", 33.33333333333333));

        // Assert the results
        assertEquals(expected.keySet(), result.keySet(), "Field names do not match");
        expected.forEach((field, expectedValues) -> {
            Map<String, Double> actualValues = result.get(field);
            assertEquals(expectedValues.size(), actualValues.size(), "Mismatch in values for field: " + field);
            expectedValues.forEach((value, percentage) -> {
                assertEquals(percentage, actualValues.get(value), 0.01, "Mismatch for value: " + value + " in field: " + field);
            });
        });
    }

    @Test
    public void testCompareJsonFields2() throws JsonProcessingException {
        // Parse JSON strings into JsonNode objects
        JsonNode node1 = objectMapper.readTree(json1);
        JsonNode node2 = objectMapper.readTree(json2);

        // Prepare input data
        List<JsonNode> jsonNodes = new ArrayList<>();
        jsonNodes.add(node1);
        jsonNodes.add(node2);

        // Call the method under test
        Map<String, Map<String, Double>> result = compareJsonFields(jsonNodes);

        // Expected output: Since both JSONs are identical, the percentages should be 100% for all fields
        Map<String, Map<String, Double>> expected = Map.ofEntries(
                Map.entry("deviations.deviations", Map.of("[]", 100.0)),
                Map.entry("planDetails.dental.show", Map.of("true", 100.0)),
                Map.entry("planDetails.dental.dentalRecall", Map.of("5 months", 50.0, "6 months", 50.0)),
                Map.entry("planDetails.dental.basicCoInsurance", Map.of("80%", 100.0)),
                Map.entry("planDetails.dental.majorCoInsurance", Map.of("Not Included", 100.0)),
                Map.entry("planDetails.dental.basicDentalMaximum", Map.of("$1,500", 100.0)),
                Map.entry("planDetails.dental.majorDentalMaximum", Map.of("Not Included", 100.0)),
                Map.entry("planDetails.dental.terminationAgeDental", Map.of("75 or retirement", 100.0)),
                Map.entry("planDetails.dental.annualDeductibleDental", Map.of("Nil", 100.0)),
                Map.entry("planDetails.dental.orthodonticCoInsurance", Map.of("Not Included", 100.0)),
                Map.entry("planDetails.dental.basicAndMajorDentalMaximum", Map.of("", 100.0)),
                Map.entry("planDetails.dental.orthodonticLifetimeMaximum", Map.of("Not Included", 100.0)),

                Map.entry("benefitPremiums.totalMonthlyPremiums", Map.of("1594.28", 100.0)),
                Map.entry("benefitPremiums.annualPremium", Map.of("19131.36", 100.0)),
                Map.entry("benefitPremiums.lifeInsurancePremium.volume", Map.of("350000", 100.0)),
                Map.entry("benefitPremiums.lifeInsurancePremium.rate", Map.of("0.1", 100.0)),
                Map.entry("benefitPremiums.lifeInsurancePremium.premium", Map.of("35.0", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.single.volume", Map.of("8", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.single.rate", Map.of("37.71", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.single.premium", Map.of("301.68", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.family.volume", Map.of("6", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.family.rate", Map.of("86.83", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.family.premium", Map.of("520.95", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.couple.volume", Map.of("0", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.couple.rate", Map.of("0", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.couple.premium", Map.of("0", 100.0))
        );

        for (String field : result.keySet()) {
            if (!expected.keySet().contains(field)) {
                log.warn(field + " is missing from expected");
            }
        }

        for (String field : expected.keySet()) {
            if (!result.keySet().contains(field)) {
                log.warn(field + " is missing from result");
            }
        }
        log.warn(result.toString());

        assertEquals(expected.keySet(), result.keySet(), "Field names do not match");

        log.warn("Differences: " + filterOutMatchingFields(result));

        expected.forEach((field, expectedValues) -> {
            Map<String, Double> actualValues = result.get(field);

            // Ensure actual values exist for the field
            assert actualValues != null : "Missing field in result: " + field;

            assertEquals(expectedValues.size(), actualValues.size(), "Mismatch in values for field: " + field);

            expectedValues.forEach((value, percentage) -> {
                Double actualPercentage = actualValues.get(value);

                // Ensure the value exists in the actual results
                assert actualPercentage != null : "Missing value for field: " + field + ", Value: " + value;

                assertEquals(percentage, actualPercentage, 0.01, "Mismatch for value: " + value + " in field: " + field);
            });
        });
    }

    @Test
    public void testCompareJsonFields3() throws JsonProcessingException {
        // Parse JSON strings into JsonNode objects
        JsonNode node1 = objectMapper.readTree(json1);
        JsonNode node2 = objectMapper.readTree(json2);
        JsonNode node3 = objectMapper.readTree(json3);

        // Prepare input data
        List<JsonNode> jsonNodes = new ArrayList<>();
        jsonNodes.add(node1);
        jsonNodes.add(node2);
        jsonNodes.add(node3);

        // Call the method under test
        Map<String, Map<String, Double>> result = compareJsonFields(jsonNodes);

        // Expected output: Since both JSONs are identical, the percentages should be 100% for all fields
        Map<String, Map<String, Double>> expected = Map.ofEntries(
                Map.entry("deviations.deviations", Map.of("[]", 100.0)),
                Map.entry("planDetails.dental.show", Map.of("true", 100.0)),
                Map.entry("planDetails.dental.dentalRecall", Map.of("5 months", 66.66666666666666, "6 months", 33.33333333333333)),
                Map.entry("planDetails.dental.basicCoInsurance", Map.of("80%", 100.0)),
                Map.entry("planDetails.dental.majorCoInsurance", Map.of("Not Included", 100.0)),
                Map.entry("planDetails.dental.basicDentalMaximum", Map.of("$1,500", 100.0)),
                Map.entry("planDetails.dental.majorDentalMaximum", Map.of("Not Included", 100.0)),
                Map.entry("planDetails.dental.terminationAgeDental", Map.of("75 or retirement", 100.0)),
                Map.entry("planDetails.dental.annualDeductibleDental", Map.of("Nil", 100.0)),
                Map.entry("planDetails.dental.orthodonticCoInsurance", Map.of("Not Included", 100.0)),
                Map.entry("planDetails.dental.basicAndMajorDentalMaximum", Map.of("", 100.0)),
                Map.entry("planDetails.dental.orthodonticLifetimeMaximum", Map.of("Not Included", 100.0)),

                Map.entry("benefitPremiums.totalMonthlyPremiums", Map.of("1594.28", 100.0)),
                Map.entry("benefitPremiums.annualPremium", Map.of("19131.36", 100.0)),
                Map.entry("benefitPremiums.lifeInsurancePremium.volume", Map.of("350000", 100.0)),
                Map.entry("benefitPremiums.lifeInsurancePremium.rate", Map.of("0.1", 100.0)),
                Map.entry("benefitPremiums.lifeInsurancePremium.premium", Map.of("35.0", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.single.volume", Map.of("8", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.single.rate", Map.of("37.71", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.single.premium", Map.of("301.68", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.family.volume", Map.of("6", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.family.rate", Map.of("86.83", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.family.premium", Map.of("520.95", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.couple.volume", Map.of("0", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.couple.rate", Map.of("0", 100.0)),
                Map.entry("benefitPremiums.extendedHealthPremium.couple.premium", Map.of("0", 100.0))
        );

        for (String field : result.keySet()) {
            if (!expected.keySet().contains(field)) {
                log.warn(field + " is missing from expected");
            }
        }

        for (String field : expected.keySet()) {
            if (!result.keySet().contains(field)) {
                log.warn(field + " is missing from result");
            }
        }
        log.warn(result.toString());
        assertEquals(expected.keySet(), result.keySet(), "Field names do not match");

        expected.forEach((field, expectedValues) -> {
            Map<String, Double> actualValues = result.get(field);

            // Ensure actual values exist for the field
            assert actualValues != null : "Missing field in result: " + field;

            assertEquals(expectedValues.size(), actualValues.size(), "Mismatch in values for field: " + field);

            expectedValues.forEach((value, percentage) -> {
                Double actualPercentage = actualValues.get(value);

                // Ensure the value exists in the actual results
                assert actualPercentage != null : "Missing value for field: " + field + ", Value: " + value;

                assertEquals(percentage, actualPercentage, 0.01, "Mismatch for value: " + value + " in field: " + field);
            });
        });
    }

    private static ObjectMapper objectMapper = new ObjectMapper();

    private static String json1 = """
            {
              "deviations": {
                "deviations": []
              },
              "planDetails": {
                "dental": {
                  "show": true,
                  "dentalRecall": "6 months",
                  "basicCoInsurance": "80%",
                  "majorCoInsurance": "Not Included",
                  "basicDentalMaximum": "$1,500",
                  "majorDentalMaximum": "Not Included",
                  "terminationAgeDental": "75 or retirement",
                  "annualDeductibleDental": "Nil",
                  "orthodonticCoInsurance": "Not Included",
                  "basicAndMajorDentalMaximum": "",
                  "orthodonticLifetimeMaximum": "Not Included"
                }
              },
              "benefitPremiums": {
                "totalMonthlyPremiums": 1594.28,
                "annualPremium": 19131.36,
                "lifeInsurancePremium": {
                  "volume": 350000,
                  "rate": 0.10,
                  "premium": 35.00
                },
                "extendedHealthPremium": {
                  "single": {
                    "volume": 8,
                    "rate": 37.71,
                    "premium": 301.68
                  },
                  "family": {
                    "volume": 6,
                    "rate": 86.83,
                    "premium": 520.95
                  },
                  "couple": {
                    "volume": 0,
                    "rate": 0,
                    "premium": 0
                  }
                }
              }
            }
            """;

        private static String json2 = """
            {
              "deviations": {
                "deviations": []
              },
              "planDetails": {
                "dental": {
                  "show": true,
                  "dentalRecall": "5 months",
                  "basicCoInsurance": "80%",
                  "majorCoInsurance": "Not Included",
                  "basicDentalMaximum": "$1,500",
                  "majorDentalMaximum": "Not Included",
                  "terminationAgeDental": "75 or retirement",
                  "annualDeductibleDental": "Nil",
                  "orthodonticCoInsurance": "Not Included",
                  "basicAndMajorDentalMaximum": "",
                  "orthodonticLifetimeMaximum": "Not Included"
                }
                },
              "benefitPremiums": {
                "totalMonthlyPremiums": 1594.28,
                "annualPremium": 19131.36,
                "lifeInsurancePremium": {
                  "volume": 350000,
                  "rate": 0.10,
                  "premium": 35.00
                },
                "extendedHealthPremium": {
                  "single": {
                    "volume": 8,
                    "rate": 37.71,
                    "premium": 301.68
                  },
                  "family": {
                    "volume": 6,
                    "rate": 86.83,
                    "premium": 520.95
                  },
                  "couple": {
                    "volume": 0,
                    "rate": 0,
                    "premium": 0
                  }
                }
              }
            }
            """;

    private static String json3 = """
            {
              "deviations": {
                "deviations": []
              },
              "planDetails": {
                "dental": {
                  "show": true,
                  "dentalRecall": "5 months",
                  "basicCoInsurance": "80%",
                  "majorCoInsurance": "Not Included",
                  "basicDentalMaximum": "$1,500",
                  "majorDentalMaximum": "Not Included",
                  "terminationAgeDental": "75 or retirement",
                  "annualDeductibleDental": "Nil",
                  "orthodonticCoInsurance": "Not Included",
                  "basicAndMajorDentalMaximum": "",
                  "orthodonticLifetimeMaximum": "Not Included"
                }
                },
              "benefitPremiums": {
                "totalMonthlyPremiums": 1594.28,
                "annualPremium": 19131.36,
                "lifeInsurancePremium": {
                  "volume": 350000,
                  "rate": 0.10,
                  "premium": 35.00
                },
                "extendedHealthPremium": {
                  "single": {
                    "volume": 8,
                    "rate": 37.71,
                    "premium": 301.68
                  },
                  "family": {
                    "volume": 6,
                    "rate": 86.83,
                    "premium": 520.95
                  },
                  "couple": {
                    "volume": 0,
                    "rate": 0,
                    "premium": 0
                  }
                }
              }
            }
            """;
}
