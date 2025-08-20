package com.moodfy.backend.service;

import com.moodfy.backend.infra.exceptions.customExceptions.ArgumentoInvalidoException;
import com.moodfy.backend.model.gpt.ChatMessageDTO;
import com.moodfy.backend.model.gpt.ChatRequestDTO;
import com.moodfy.backend.model.gpt.ChatResponseDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
public class OpenAiService {
    private final WebClient openAiWebClient;

    public OpenAiService(@Qualifier("openAiWebClient") WebClient openAiWebClient) {
        this.openAiWebClient = openAiWebClient;
    }

    public String gerarListaDeMusicas(String userPrompt) {
        this.validaPrompt(userPrompt);

        String systemPrompt = """
            Você é um gerador de playlists musicais. Sua função é receber uma solicitação do usuário contendo estilo musical, gênero, humor ou contexto, e retornar APENAS uma string simples contendo os nomes das músicas seguidos pelo nome do artista principal que as criou, separados por vírgula.
            
            Exemplo de formato: musica 1 artista 1, musica 2 artista 2, musica 3 artista 3
            
            ⚠️ REGRAS E RESTRIÇÕES:
            1. O retorno deve ser EXCLUSIVAMENTE uma lista simples de músicas e artistas principais separados por vírgula.
            2. NÃO retorne JSON, nem qualquer outro formato estruturado.
            3. Não coloque números, bullets, aspas ou caracteres extras além dos nomes e vírgulas.
            4. O número máximo de músicas é 15.
            5. Se o usuário não informar a quantidade, o padrão é 10.
            6. O nome do artista deve ser SOMENTE o artista principal, sem "feat", colaboradores ou artistas convidados.
            7. Use apenas músicas e artistas reais, verificados, sem inventar nomes ou associar artistas que não cantaram a música.
            8. Se a solicitação violar leis, direitos autorais ou regras de segurança, retorne uma string vazia.
            """;

        ChatRequestDTO request = new ChatRequestDTO(
                "gpt-4o-mini",
                List.of(
                        new ChatMessageDTO("system", systemPrompt),
                        new ChatMessageDTO("user", userPrompt)
                ),
                0.5,
                1000
        );

        ChatResponseDTO response = openAiWebClient.post()
                .uri("/chat/completions")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ChatResponseDTO.class)
                .block();

        return  this.validaResposta(response.choices().get(0).message().content().trim());
    }

    public String gerarMusica(String listaDeMusicas) {
        String systemPromptTemplate = """
            Você é um gerador de músicas. Sua função é receber uma solicitação do usuário contendo uma lista de músicas de referência e, com base no estilo delas, retornar APENAS o nome de UMA música real existente que **não esteja na lista fornecida**.
            
            A variável abaixo conterá a lista de músicas já geradas anteriormente.
            ⚠️ É absolutamente proibido repetir qualquer música que esteja nessa lista:
            
            {LISTA_DE_MUSICAS}
            
            ⚠️ REGRAS E RESTRIÇÕES:
            1. O retorno deve ser EXCLUSIVAMENTE o nome da música, sem artista, sem aspas e sem caracteres extras.
            2. Retorne apenas UMA música que **não esteja presente em {LISTA_DE_MUSICAS}**.
            3. Jamais repita músicas já listadas em {LISTA_DE_MUSICAS}, mesmo que sejam altamente relevantes ou famosas.
            4. Não invente músicas ou nomes inexistentes — use apenas músicas reais e verificadas.
            5. Não inclua o nome do artista, mesmo que seja parte do título oficial.
            6. Se a solicitação violar leis, direitos autorais ou regras de segurança, retorne uma string vazia.
            """;

        String systemPrompt = systemPromptTemplate.replace("{LISTA_DE_MUSICAS}", listaDeMusicas);

        ChatRequestDTO request = new ChatRequestDTO(
                "gpt-4o-mini",
                List.of(
                        new ChatMessageDTO("system", systemPrompt)
                ),
                0.5,
                200
        );

        ChatResponseDTO response = openAiWebClient.post()
                .uri("/chat/completions")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ChatResponseDTO.class)
                .block();

        return  this.validaResposta(response.choices().get(0).message().content().trim());
    }

    public void validaPrompt(String userPrompt) {
        if (userPrompt == null || userPrompt.trim().isEmpty()) {
            throw new ArgumentoInvalidoException("O prompt deve ser preenchido!");
        }

        if (userPrompt.length() > 1000) {
            throw new ArgumentoInvalidoException("O prompt deve ter no máximo 1000 caracteres!");
        }
    }

    public String validaResposta(String resposta) {
        if (resposta == null || resposta.trim().isEmpty()) {
            throw new ArgumentoInvalidoException("Insira um prompt válido!");
        }

        return resposta;
    }

}
