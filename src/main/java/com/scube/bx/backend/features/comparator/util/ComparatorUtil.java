package com.scube.bx.backend.features.comparator.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scube.bx.backend.db.entity.Plan;
import com.scube.bx.backend.db.entity.Quote;
import com.scube.bx.backend.features.comparator.quote.IQuoteDto;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

@UtilityClass
public class ComparatorUtil {
    static ObjectMapper objectMapper = new ObjectMapper();

    @SneakyThrows
    public static String writeValueAsString(Object object) {
        return objectMapper.writeValueAsString(object);
    }

    @SneakyThrows
    public static <T> T readValue(String jsonString, Class<T> valueType) {
        if (jsonString == null) {
            return null;
        }
        return objectMapper.readValue(jsonString, valueType);
    }

    @SneakyThrows
    public <T> T readValue(String content, TypeReference<T> valueTypeRef) {
       if (content == null) {
           return null;
       }

       return objectMapper.readValue(content, valueTypeRef);
    }

    @SneakyThrows
    public static Map<String, Serializable> getMap(Object obj) {
        if (obj == null) {
            return null;
        } else if (obj instanceof Map) {
            return (Map<String, Serializable>) obj;
        } else if (obj instanceof String) {
            return objectMapper.readValue((String) obj, new TypeReference<LinkedHashMap<String, Serializable>>() {});
        }

        return objectMapper.convertValue(obj, new TypeReference<LinkedHashMap<String, Serializable>>() {});
    }

    @SneakyThrows
    public static <T> T convertValue(Object fromValue, Class<T> toValueType) {
        if (fromValue == null) {
            return null;
        }
        return objectMapper.convertValue(fromValue, toValueType);
    }

    @SneakyThrows
    public static JsonNode readTree(String tree) {
        if (tree == null) {
            return null;
        }
        return objectMapper.readTree(tree);
    }

    @SneakyThrows
    public static String writeTree(JsonNode node) {
        if (node == null) {
            return null;
        }
        return objectMapper.writeValueAsString(node);
    }


    public static String sanitizeLLMResponse(String response) {
        int start = response.indexOf('{');
        int end = response.lastIndexOf('}');

        if (start != -1 && end != -1 && start < end) {
            return response.substring(start, end + 1);
        } else {
            throw new IllegalArgumentException("Invalid JSON response");
        }
    }

    public static String removeNonAsciiChars(String text) {
        // Regex to match any non-ASCII printable character and replace it with an empty string
        // This will remove anything that is not a standard letter, digit, or common punctuation
        String regex = "[^\\x20-\\x7E]";
        return text.replaceAll(regex, "");
    }

    public static boolean isNotEmptyMap(Map map) {
        return map != null && !map.isEmpty();
    }

    // Always start by prioritizing NEW quote types first
    public static Comparator<IQuoteDto> currentQuoteFirstComparator = Comparator.comparing(
            q -> q.getQuoteType() == Quote.Type.CURRENT ? 0 : 1
    );

    public static Comparator<IQuoteDto> lowestPriceFirstComparator = Comparator.comparing(
            IQuoteDto::totalMonthlyPremiums,
            Comparator.nullsLast(BigDecimal::compareTo)
    );

    public static Comparator<IQuoteDto> highestPriceFirstComparator = Comparator.comparing(
            IQuoteDto::totalMonthlyPremiums,
            Comparator.<BigDecimal>nullsLast(Comparator.reverseOrder())
    );

    public static Comparator<IQuoteDto> alphabeticalQuoteComparator = Comparator.comparing(
            q -> q.getCarrier() != null ? q.getCarrier().getDescription() : null,
            Comparator.nullsLast(String::compareToIgnoreCase)
    );

    public static Comparator<IQuoteDto> getQuoteComparator(Plan.QuoteSortOrder quoteSortOrder, Plan.Status planStatus) {
        return switch (quoteSortOrder) {
            case ALPHABETIC -> currentQuoteFirstComparator.thenComparing(alphabeticalQuoteComparator);
            case LOWEST_PRICE -> currentQuoteFirstComparator.thenComparing(lowestPriceFirstComparator);
            case HIGHEST_PRICE -> currentQuoteFirstComparator.thenComparing(highestPriceFirstComparator);
            case null, default -> {
                Comparator<IQuoteDto> fallbackComparator = Comparator
                        .comparing((IQuoteDto q) -> {
                            if (planStatus == Plan.Status.IN_PROGRESS) {
                                return q.getCarrier() != null ? q.getCarrier().getDescription() : null;
                            } else {
                                return null;
                            }
                        }, Comparator.nullsLast(String::compareToIgnoreCase))
                        .thenComparing(lowestPriceFirstComparator);

                yield currentQuoteFirstComparator.thenComparing(fallbackComparator);
            }
        };
    }

    public static String toCamelCase(String str) {
        if (str == null || str.isEmpty()) {
            return str;  // Return null or empty string as is
        }

        // Split the string into words
        String[] words = str.split("\\s+");
        StringBuilder camelCaseString = new StringBuilder();

        // Iterate over each word
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (!word.isEmpty()) {
                // For the first word, make it lowercase; for others, capitalize the first letter
                if (i == 0) {
                    camelCaseString.append(word.substring(0, 1).toLowerCase())
                            .append(word.substring(1).toLowerCase());
                } else {
                    camelCaseString.append(word.substring(0, 1).toUpperCase())
                            .append(word.substring(1).toLowerCase());
                }
            }
        }

        return camelCaseString.toString();
    }
}
