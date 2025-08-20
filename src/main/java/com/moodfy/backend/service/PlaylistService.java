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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlaylistService {
    private final WebClient deezerWebClient;
    private final OpenAiService openAiService;
    private final ObjectMapper objectMapper;

    public PlaylistService(@Qualifier("deezerWebClient") WebClient deezerWebClient, OpenAiService openAiService, ObjectMapper objectMapper) {
        this.deezerWebClient = deezerWebClient;
        this.openAiService = openAiService;
        this.objectMapper = objectMapper;
    }

    public List<MusicaDTO> gerarPlaylist(String prompt) throws JsonProcessingException {
        String listaDeNomesMusicas = this.openAiService.gerarListaDeMusicas(prompt);
        List<String> nomesMusicas = this.extrairNomesMusicas(listaDeNomesMusicas);
        List<MusicaDTO> musicas = new ArrayList<>();

        for (String nomeMusica : nomesMusicas) {
            String query = UriUtils.encodeQuery(nomeMusica, StandardCharsets.UTF_8);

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
                musicas.add(new MusicaDTO(id, titulo, artista, albumCover, preview, formatarTempo(duracaoSegundos), linkMusica, linkArtista));
            }
        }

        return musicas;
    }

    public List<String> extrairNomesMusicas(String listaDeNomesMusicas) {
        if (listaDeNomesMusicas == null || listaDeNomesMusicas.isBlank()) {
            return List.of();
        }

        return Arrays.stream(listaDeNomesMusicas.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .limit(15)
                .collect(Collectors.toList());
    }

    private String formatarTempo(int segundos) {
        int minutos = segundos / 60;
        int restoSegundos = segundos % 60;
        return String.format("%d:%02d", minutos, restoSegundos);
    }
}
