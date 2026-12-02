package com.atlas.backend_atlas.dto;

/** Resultado de POST /user/me/photo. [versao] é o ETag da nova foto. */
public record FotoPerfilResponse(String versao) {}
