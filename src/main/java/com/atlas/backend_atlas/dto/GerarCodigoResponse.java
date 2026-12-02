package com.atlas.backend_atlas.dto;

import com.atlas.backend_atlas.entity.Permissao;

import java.time.LocalDateTime;
import java.util.Set;

public record GerarCodigoResponse(
        String codigo,
        LocalDateTime expiraEm,
        long validadeSegundos,
        Set<Permissao> permissoes
) {}
