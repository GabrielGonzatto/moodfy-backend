package com.moodfy.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moodfy.backend.model.musica.MusicaDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@Service
public class MusicaService {

    private final OpenAiService openAiService;
    private final ObjectMapper objectMapper;
    private final WebClient deezerWebClient;

    public MusicaService(OpenAiService openAiService, ObjectMapper objectMapper, @Qualifier("deezerWebClient") WebClient deezerWebClient) {
        this.openAiService = openAiService;
        this.objectMapper = objectMapper;
        this.deezerWebClient = deezerWebClient;
    }

    public MusicaDTO gerarMusica(String musicasJaGeradas) throws JsonProcessingException {
        String musica = this.openAiService.gerarMusica(musicasJaGeradas);

        String query = UriUtils.encodeQuery(musica, StandardCharsets.UTF_8);

        String resposta = deezerWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search")
                        .queryParam("q", query)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        JsonNode root = objectMapper.readTree(resposta);
        JsonNode firstTrack = root.path("data").get(0);

        if (firstTrack != null) {
            long id = firstTrack.path("id").asLong();
            String titulo = firstTrack.path("title").asText();
            String artista = firstTrack.path("artist").path("name").asText();
            String albumCover = firstTrack.path("album").path("cover_big").asText();
            String preview = firstTrack.path("preview").asText();
            int duracaoSegundos = firstTrack.path("duration").asInt();
            String linkMusica = firstTrack.path("link").asText();
            String linkArtista = firstTrack.path("artist").path("link").asText();
            return new MusicaDTO(id, titulo, artista, albumCover, preview, formatarTempo(duracaoSegundos), linkMusica, linkArtista);
        }

        return null;
    }

    private String formatarTempo(int segundos) {
        int minutos = segundos / 60;
        int restoSegundos = segundos % 60;
        return String.format("%d:%02d", minutos, restoSegundos);
    }
}
