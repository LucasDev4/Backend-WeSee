package com.atlas.backend_atlas.dto;

import com.atlas.backend_atlas.entity.Permissao;

import java.util.Set;

public record GerarCodigoRequest(Set<Permissao> permissoes) {}
