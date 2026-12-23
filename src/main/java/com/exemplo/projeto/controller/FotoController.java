package com.exemplo.projeto.controller;

import com.exemplo.projeto.model.Foto;
import com.exemplo.projeto.service.FotoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/fotos")
@CrossOrigin(origins = "*") // Permite requisições de frontends (ex: React, Vue, HTML puro)
public class FotoController {

    @Autowired
    private FotoService fotoService;

    @Value("${app.delete.password:sim_tio}")
    private String deletePassword;

    @GetMapping
    public List<Foto> listarFotos() {
        return fotoService.listarTodas();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Foto> fazerUpload(
            @RequestParam("arquivo") MultipartFile arquivo,
            @RequestParam("titulo") String titulo,
            @RequestParam(value = "descricao", required = false) String descricao) {
        try {
            Foto fotoSalva = fotoService.salvar(arquivo, titulo, descricao);
            return ResponseEntity.status(HttpStatus.CREATED).body(fotoSalva);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarFoto(
            @PathVariable Long id,
            @RequestHeader(value = "X-Delete-Password", required = false) String senha) {
        if (senha == null || !senha.equals(deletePassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            fotoService.deletar(id);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}


