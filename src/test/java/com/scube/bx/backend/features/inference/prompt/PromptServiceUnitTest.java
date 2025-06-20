package com.scube.bx.backend.features.inference.prompt;

import com.scube.bx.backend.db.entity.Prompt;
import com.scube.bx.backend.db.repository.PromptRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;


@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class PromptServiceUnitTest {
    @InjectMocks
    private PromptService promptService;
    private PromptRepository promptRepository;

    PromptMapper promptMapper = new PromptMapperImpl();

    @Test
    public void testBuildPromptFromString() {
        // Arrange
        String template = "Hello, {name}!";
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("name", "John {lastName}");
        parameters.put("lastName", "Doe");

        // Act
        String result = promptService.buildPrompt(template, parameters);

        // Assert
        assert result.equals("Hello, John Doe!");
    }

    @Test
    public void testBuildPromptFromPromptEntity() {
        // Arrange
        String template = "Hello, {name}!";
        Prompt prompt = new Prompt();
        prompt.setText(template);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("name", "John {lastName}");
        parameters.put("lastName", "Doe");

        // Act
        String result = promptService.buildPrompt(template, parameters);

        // Assert
        assert result.equals("Hello, John Doe!");
    }
}