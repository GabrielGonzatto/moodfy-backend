package com.moodfy.backend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.moodfy.backend.model.musica.MusicaDTO;
import com.moodfy.backend.service.MusicaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/musica")
public class MusicaController {

    private final MusicaService musicaService;

    public MusicaController(MusicaService musicaService) {
        this.musicaService = musicaService;
    }

    @PostMapping("/gerarMusica")
    public ResponseEntity<MusicaDTO> gerarMusica(@RequestBody String listaDeMusicas) throws JsonProcessingException {
        return ResponseEntity.ok(musicaService.gerarMusica(listaDeMusicas));
    }
}
