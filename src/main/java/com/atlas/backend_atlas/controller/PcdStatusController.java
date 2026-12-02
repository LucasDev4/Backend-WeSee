package com.atlas.backend_atlas.controller;

import com.atlas.backend_atlas.dto.PublicarStatusResponse;
import com.atlas.backend_atlas.dto.StatusPcdRequest;
import com.atlas.backend_atlas.entity.User;
import com.atlas.backend_atlas.service.StatusPcdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** O app do PCD publica aqui o status do próprio aparelho. A identidade vem SEMPRE do token (nunca do corpo). */
@RestController
@RequestMapping("/api/pcd/status")
@RequiredArgsConstructor
@Tag(name = "Status do PCD (publicação)", description = "Somente PCD_VISUAL. Só guarda se houver um responsável vinculado com a "
        + "permissão STATUS_DISPOSITIVO; guarda apenas o último status.")
public class PcdStatusController {

    private final StatusPcdService service;

    @PostMapping
    @Operation(summary = "PCD publica o status do seu aparelho (bateria, IA, localização)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Processado (armazenado=false se ninguém está autorizado)"),
            @ApiResponse(responseCode = "400", description = "Valores inválidos"),
            @ApiResponse(responseCode = "403", description = "Conta não é PCD_VISUAL")})
    public PublicarStatusResponse publicar(@AuthenticationPrincipal User pcd, @RequestBody @Valid StatusPcdRequest request) {
        return service.publicar(pcd, request);
    }
}
