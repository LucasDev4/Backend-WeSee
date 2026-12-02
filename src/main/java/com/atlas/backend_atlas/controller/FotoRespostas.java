package com.atlas.backend_atlas.controller;

import com.atlas.backend_atlas.service.FotoPerfilService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

/**
 * Monta a resposta HTTP de uma foto: 404 se não existe, 304 se o app já tem esta versão (If-None-Match = ETag) e 200 com
 * os bytes caso contrário. A AUTORIZAÇÃO é de quem chama; aqui só se serve. {@code private, no-cache}: o app sempre revalida.
 */
final class FotoRespostas {

    private FotoRespostas() {}

    static ResponseEntity<byte[]> servir(FotoPerfilService service, Long userId, String ifNoneMatch) {
        Optional<String> etag = service.etag(userId);
        if (etag.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        CacheControl cache = CacheControl.noCache().cachePrivate();
        if (ifNoneMatch != null && ifNoneMatch.contains(etag.get())) {
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(etag.get()).cacheControl(cache).build();
        }
        return service.obter(userId)
                .map(f -> ResponseEntity.ok()
                        .eTag(f.etag())
                        .cacheControl(cache)
                        .contentType(MediaType.parseMediaType(f.contentType()))
                        .body(f.conteudo()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
