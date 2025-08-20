package com.moodfy.backend.model.gpt;

import java.util.List;

public record ChatRequestDTO(String model, List<ChatMessageDTO> messages, double temperature, int max_tokens) {
}
