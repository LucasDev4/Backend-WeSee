package com.atlas.backend_atlas.entity;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum Permissao {
    LOCALIZACAO,
    STATUS_DISPOSITIVO,
    ALERTAS,
    HISTORICO_ROTAS;

    public static final Set<Permissao> PADRAO =
            Collections.unmodifiableSet(EnumSet.of(LOCALIZACAO, STATUS_DISPOSITIVO, ALERTAS));
}
