package com.atlas.backend_atlas.service;

import com.atlas.backend_atlas.entity.FotoPerfil;
import com.atlas.backend_atlas.entity.User;
import com.atlas.backend_atlas.repository.FotoPerfilRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Foto de perfil. Guarda e devolve a foto do PRÓPRIO usuário; NÃO autoriza ninguém: quem entrega a foto de um PCD a um
 * responsável deve chamar antes {@link AutorizacaoVinculoService#exigirVinculoAtivo}.
 */
@Service
public class FotoPerfilService {

    /** Foto pronta para enviar: bytes, tipo e ETag (versão). */
    public record Foto(byte[] conteudo, String contentType, String etag) {}

    private final FotoPerfilRepository repository;
    private final Clock clock;
    private final int maxBytes;

    public FotoPerfilService(FotoPerfilRepository repository, Clock clock,
                             @Value("${atlas.photo.max-bytes:1048576}") int maxBytes) {
        this.repository = repository;
        this.clock = clock;
        this.maxBytes = maxBytes;
    }

    /** Valida e grava (substitui a anterior). @return o ETag da nova foto. */
    @Transactional
    public String salvar(User user, byte[] bytes) {
        String tipo = ImagemPerfilValidator.validar(bytes, maxBytes);
        FotoPerfil foto = repository.findById(user.getId()).orElseGet(() -> {
            FotoPerfil nova = new FotoPerfil();
            nova.setUserId(user.getId());
            return nova;
        });
        foto.setConteudo(bytes);
        foto.setContentType(tipo);
        foto.setTamanhoBytes(bytes.length);
        foto.setAtualizadaEm(LocalDateTime.now(clock));
        repository.save(foto);
        return etag(foto.getAtualizadaEm());
    }

    /** ETag atual, sem ler a imagem. Vazio = o usuário não tem foto. */
    @Transactional(readOnly = true)
    public Optional<String> etag(Long userId) {
        return repository.findAtualizadaEm(userId).map(this::etag);
    }

    @Transactional(readOnly = true)
    public Optional<Foto> obter(Long userId) {
        return repository.findById(userId)
                .map(f -> new Foto(f.getConteudo(), f.getContentType(), etag(f.getAtualizadaEm())));
    }

    private String etag(LocalDateTime atualizadaEm) {
        return "\"" + atualizadaEm.atZone(clock.getZone()).toInstant().toEpochMilli() + "\"";
    }
}
