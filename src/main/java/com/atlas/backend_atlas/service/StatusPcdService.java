package com.atlas.backend_atlas.service;

import com.atlas.backend_atlas.dto.PublicarStatusResponse;
import com.atlas.backend_atlas.dto.StatusPcdRequest;
import com.atlas.backend_atlas.dto.StatusPcdResponse;
import com.atlas.backend_atlas.entity.Permissao;
import com.atlas.backend_atlas.entity.StatusPcd;
import com.atlas.backend_atlas.entity.TipoUsuario;
import com.atlas.backend_atlas.entity.User;
import com.atlas.backend_atlas.repository.StatusPcdRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Status do aparelho do PCD (bateria, IA, localização) para o responsável.
 * <ul>
 *   <li><b>Publicar</b>: só o próprio PCD (identidade vem do token). Só é gravado se existir um vínculo ATIVO com a permissão
 *       STATUS_DISPOSITIVO; caso contrário nada fica guardado (e o status antigo é apagado).</li>
 *   <li><b>Consultar</b>: SEM autorização aqui; chame depois de {@link AutorizacaoVinculoService#exigirAcesso}.</li>
 * </ul>
 */
@Service
public class StatusPcdService {

    private final StatusPcdRepository repository;
    private final AutorizacaoVinculoService autorizacao;
    private final Clock clock;
    private final long onlineTtlSeconds;

    public StatusPcdService(StatusPcdRepository repository, AutorizacaoVinculoService autorizacao, Clock clock,
                            @Value("${atlas.status.online-ttl-seconds:180}") long onlineTtlSeconds) {
        this.repository = repository;
        this.autorizacao = autorizacao;
        this.clock = clock;
        this.onlineTtlSeconds = onlineTtlSeconds;
    }

    @Transactional
    public PublicarStatusResponse publicar(User pcd, StatusPcdRequest req) {
        VinculoRegras.exigirTipo(pcd, TipoUsuario.PCD_VISUAL, "Somente a pessoa PCD visual compartilha o status do próprio aparelho.");

        if (!autorizacao.existeResponsavelComPermissao(pcd.getId(), Permissao.STATUS_DISPOSITIVO)) {
            repository.deleteById(pcd.getId());
            return new PublicarStatusResponse(false, "Nenhum responsável com permissão de status: nada foi guardado.");
        }
        StatusPcd atual = repository.findById(pcd.getId()).orElseGet(() -> {
            StatusPcd novo = new StatusPcd();
            novo.setPcdId(pcd.getId());
            return novo;
        });
        atual.setBateriaPercentual(req.bateriaPercentual());
        atual.setCarregando(req.carregando());
        atual.setIaAtiva(Boolean.TRUE.equals(req.iaAtiva()));
        atual.setLocalizacaoAtiva(Boolean.TRUE.equals(req.localizacaoAtiva()));
        atual.setAtualizadoEm(LocalDateTime.now(clock));
        repository.save(atual);
        return new PublicarStatusResponse(true, "Status atualizado.");
    }

    /** Último status do PCD, ou vazio. NÃO autoriza: chame depois de AutorizacaoVinculoService.exigirAcesso. */
    @Transactional(readOnly = true)
    public Optional<StatusPcdResponse> consultar(Long pcdId) {
        return repository.findById(pcdId).map(s -> {
            Instant quando = s.getAtualizadoEm().atZone(clock.getZone()).toInstant();
            long idade = Math.max(0, Duration.between(quando, clock.instant()).getSeconds());
            return new StatusPcdResponse(s.getBateriaPercentual(), s.getCarregando(), s.isIaAtiva(), s.isLocalizacaoAtiva(),
                    idade <= onlineTtlSeconds, quando.toString(), idade);
        });
    }
}
