package com.exemplo.projeto.service;

import com.exemplo.projeto.model.Foto;
import com.exemplo.projeto.repository.FotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FotoService {

    private final Path diretorioUploads = Paths.get("uploads").toAbsolutePath().normalize();

    @Autowired
    private FotoRepository fotoRepository;

    public FotoService() {
        try {
            Files.createDirectories(diretorioUploads);
        } catch (IOException e) {
            throw new RuntimeException("Não foi possível criar o diretório para uploads!", e);
        }
    }

    public List<Foto> listarTodas() {
        return fotoRepository.findAll();
    }

    public Optional<Foto> buscarPorId(Long id) {
        return fotoRepository.findById(id);
    }

    public Foto salvar(MultipartFile arquivo, String titulo, String descricao) throws IOException {
        String nomeOriginal = arquivo.getOriginalFilename();
        String extensao = "";
        if (nomeOriginal != null && nomeOriginal.contains(".")) {
            extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf("."));
        }
        
        String nomeUnico = UUID.randomUUID().toString() + extensao;
        Path caminhoAlvo = diretorioUploads.resolve(nomeUnico);
        
        Files.copy(arquivo.getInputStream(), caminhoAlvo, StandardCopyOption.REPLACE_EXISTING);

        Foto foto = new Foto();
        foto.setTitulo(titulo);
        foto.setDescricao(descricao);
        foto.setNomeArquivo(nomeUnico);

        return fotoRepository.save(foto);
    }

    public void deletar(Long id) throws IOException {
        Optional<Foto> fotoOpt = fotoRepository.findById(id);
        if (fotoOpt.isPresent()) {
            Foto foto = fotoOpt.get();
            Path caminhoArquivo = diretorioUploads.resolve(foto.getNomeArquivo());
            Files.deleteIfExists(caminhoArquivo);
            fotoRepository.delete(foto);
        }
    }

    public Path carregarArquivo(String nomeArquivo) {
        return diretorioUploads.resolve(nomeArquivo);
    }
}
