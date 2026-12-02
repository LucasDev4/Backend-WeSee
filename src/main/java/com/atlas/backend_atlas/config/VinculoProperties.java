package com.atlas.backend_atlas.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "vinculo")
public class VinculoProperties {
    private int codigoTamanho = 6;
    private int codigoValidadeSegundos = 300;
    private int maxGeracoesJanela = 5;
    private int janelaGeracaoMinutos = 10;
    private int maxTentativasFalhas = 5;
    private int janelaTentativasMinutos = 15;
    private String codigoSegredo = "";
}
