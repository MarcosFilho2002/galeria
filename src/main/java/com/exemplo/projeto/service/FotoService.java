package com.exemplo.projeto.service;

import com.exemplo.projeto.model.Foto;
import com.exemplo.projeto.repository.FotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FotoService {

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.key}")
    private String supabaseKey;

    @Value("${supabase.bucket}")
    private String supabaseBucket;

    @Autowired
    private FotoRepository fotoRepository;

    private final RestTemplate restTemplate = new RestTemplate();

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
        
        // URL da API REST do Supabase Storage
        String urlUpload = supabaseUrl + "/storage/v1/object/" + supabaseBucket + "/" + nomeUnico;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + supabaseKey);
        headers.set("apikey", supabaseKey);
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        HttpEntity<byte[]> requestEntity = new HttpEntity<>(arquivo.getBytes(), headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(urlUpload, HttpMethod.POST, requestEntity, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Erro ao enviar arquivo para o Supabase Storage: " + response.getStatusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Falha ao comunicar com Supabase Storage", e);
        }

        // URL pública do Supabase Storage
        String urlPublica = supabaseUrl + "/storage/v1/object/public/" + supabaseBucket + "/" + nomeUnico;

        Foto foto = new Foto();
        foto.setTitulo(titulo);
        foto.setDescricao(descricao);
        foto.setNomeArquivo(urlPublica); // Armazenamos a URL completa ou nome

        return fotoRepository.save(foto);
    }

    public void deletar(Long id) throws IOException {
        Optional<Foto> fotoOpt = fotoRepository.findById(id);
        if (fotoOpt.isPresent()) {
            Foto foto = fotoOpt.get();
            String nomeArquivo = foto.getNomeArquivo();
            
            // Extrair o nome do arquivo da URL pública
            if (nomeArquivo != null && nomeArquivo.contains("/")) {
                nomeArquivo = nomeArquivo.substring(nomeArquivo.lastIndexOf("/") + 1);
            }

            String urlDelete = supabaseUrl + "/storage/v1/object/" + supabaseBucket + "/" + nomeArquivo;

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + supabaseKey);
            headers.set("apikey", supabaseKey);

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            try {
                restTemplate.exchange(urlDelete, HttpMethod.DELETE, requestEntity, String.class);
            } catch (Exception e) {
                // Log opcional se falhar ao deletar do storage, mas prossegue deletando do banco
                System.err.println("Aviso: Não foi possível deletar a imagem do Supabase Storage: " + e.getMessage());
            }

            fotoRepository.delete(foto);
        }
    }
}

