package com.atlas.backend_atlas.controller;

import com.atlas.backend_atlas.dto.FotoPerfilResponse;
import com.atlas.backend_atlas.entity.User;
import com.atlas.backend_atlas.exception.InvalidImageException;
import com.atlas.backend_atlas.service.FotoPerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Foto de perfil do PRÓPRIO usuário autenticado (PCD ou responsável). O dono vem SEMPRE do token.
 * A foto de um PCD para o responsável vinculado é servida por ResponsavelDadosController (GET .../foto).
 */
@RestController
@RequestMapping("/user/me/photo")
@RequiredArgsConstructor
@Tag(name = "Foto de perfil", description = "Exige JWT. A foto fica no banco e acompanha a conta (sobrevive a logout, troca de aparelho e reinstalação).")
public class FotoPerfilController {

    private final FotoPerfilService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Define (ou troca) a foto do usuário autenticado", description = "multipart, campo \"foto\". JPEG ou PNG, até atlas.photo.max-bytes.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Foto salva; devolve a versão (ETag)"),
            @ApiResponse(responseCode = "400", description = "Arquivo ausente, formato ou dimensões inválidos"),
            @ApiResponse(responseCode = "413", description = "Arquivo maior que o limite")})
    public FotoPerfilResponse enviar(@AuthenticationPrincipal User user, @RequestParam("foto") MultipartFile foto) {
        try {
            return new FotoPerfilResponse(service.salvar(user, foto.getBytes()));
        } catch (IOException e) {
            throw new InvalidImageException("Não foi possível ler a imagem enviada.");
        }
    }

    @GetMapping
    @Operation(summary = "Foto do usuário autenticado", description = "404 se não houver foto; 304 se If-None-Match for o ETag atual.")
    public ResponseEntity<byte[]> minha(@AuthenticationPrincipal User user,
                                        @RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch) {
        return FotoRespostas.servir(service, user.getId(), ifNoneMatch);
    }
}
