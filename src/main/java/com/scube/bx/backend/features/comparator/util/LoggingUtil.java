package com.scube.bx.backend.features.comparator.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class LoggingUtil {
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void logCurrentMethod() {
        if (log.isDebugEnabled()) {
            StackTraceElement element = Thread.currentThread().getStackTrace()[2];
            String fullClassName = element.getClassName();
            String simpleClassName = fullClassName.substring(fullClassName.lastIndexOf('.') + 1);
            log.debug("{}.{}()", simpleClassName, element.getMethodName());
        }
    }

    public static void logLargeObject(Object... args) {
        if (!log.isDebugEnabled() || args == null || args.length == 0) return;

        StringBuilder finalMessage = new StringBuilder();

        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];

            if (arg instanceof String template) {
                // Append plain string or placeholder
                finalMessage.append(template);
            } else {
                try {
                    String json = objectMapper.writeValueAsString(arg);
                    finalMessage.append("\n").append(json);
                } catch (Exception e) {
                    finalMessage.append("[Error serializing: ").append(e.getMessage()).append("]");
                }
            }

            finalMessage.append(" ");
        }

        log.debug(finalMessage.toString().trim());
    }
}
