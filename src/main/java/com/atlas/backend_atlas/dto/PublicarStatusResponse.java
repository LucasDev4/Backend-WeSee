package com.atlas.backend_atlas.dto;

/** Resultado de POST /api/pcd/status. [armazenado] = false quando ninguém está autorizado a ver o status. */
public record PublicarStatusResponse(boolean armazenado, String mensagem) {}
