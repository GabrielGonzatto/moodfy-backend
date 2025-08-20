package com.moodfy.backend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.moodfy.backend.model.musica.MusicaDTO;
import com.moodfy.backend.service.PlaylistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/playlist")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @PostMapping("/gerarPlaylist")
    public ResponseEntity<List<MusicaDTO>> gerarPlaylist(@RequestBody String prompt) throws JsonProcessingException {
        return ResponseEntity.ok(playlistService.gerarPlaylist(prompt));
    }
}
