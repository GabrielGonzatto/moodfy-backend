package com.moodfy.backend.model.gpt;

import java.util.List;

public record ChatResponseDTO(List<Choice> choices) {
    public record Choice(Message message) {}
    public record Message(String role, String content) {}
}
