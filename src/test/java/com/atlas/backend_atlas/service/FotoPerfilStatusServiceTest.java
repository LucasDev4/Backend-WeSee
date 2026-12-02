package com.atlas.backend_atlas.service;

import com.atlas.backend_atlas.dto.PublicarStatusResponse;
import com.atlas.backend_atlas.dto.StatusPcdRequest;
import com.atlas.backend_atlas.entity.FotoPerfil;
import com.atlas.backend_atlas.entity.Permissao;
import com.atlas.backend_atlas.entity.StatusPcd;
import com.atlas.backend_atlas.entity.User;
import com.atlas.backend_atlas.exception.InvalidImageException;
import com.atlas.backend_atlas.exception.VinculoException;
import com.atlas.backend_atlas.repository.FotoPerfilRepository;
import com.atlas.backend_atlas.repository.StatusPcdRepository;
import com.atlas.backend_atlas.support.TestUsers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FotoPerfilStatusServiceTest {

    @Mock FotoPerfilRepository fotos;
    @Mock StatusPcdRepository statusRepo;
    @Mock AutorizacaoVinculoService autorizacao;

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-28T15:00:00Z"), ZoneOffset.UTC);

    private FotoPerfilService fotoService() { return new FotoPerfilService(fotos, clock, 1_048_576); }
    private StatusPcdService statusService() { return new StatusPcdService(statusRepo, autorizacao, clock, 180); }

    private static byte[] jpeg() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB), "jpg", out);
        return out.toByteArray();
    }

    // ---------- foto ----------

    @Test
    void salvaAFotoDoProprioUsuarioComEtagDoHorarioDoServidor() throws IOException {
        User user = TestUsers.responsavel(2L);
        when(fotos.findById(2L)).thenReturn(Optional.empty());
        String etag = fotoService().salvar(user, jpeg());
        ArgumentCaptor<FotoPerfil> cap = ArgumentCaptor.forClass(FotoPerfil.class);
        verify(fotos).save(cap.capture());
        assertThat(cap.getValue().getUserId()).isEqualTo(2L);                 // dono = token, nunca o corpo
        assertThat(cap.getValue().getContentType()).isEqualTo("image/jpeg");
        assertThat(etag).isEqualTo("\"" + Instant.parse("2026-11-28T15:00:00Z").toEpochMilli() + "\"");
    }

    @Test
    void naoGravaImagemInvalida() {
        assertThatThrownBy(() -> fotoService().salvar(TestUsers.pcd(1L), "nao sou imagem".getBytes()))
                .isInstanceOf(InvalidImageException.class);
        verify(fotos, never()).save(any());
    }

    @Test
    void etagSemLerOBlobEVazioSemFoto() {
        when(fotos.findAtualizadaEm(1L)).thenReturn(Optional.empty());
        assertThat(fotoService().etag(1L)).isEmpty();
        when(fotos.findAtualizadaEm(1L)).thenReturn(Optional.of(LocalDateTime.of(2026, 11, 28, 15, 0)));
        assertThat(fotoService().etag(1L)).contains("\"" + Instant.parse("2026-11-28T15:00:00Z").toEpochMilli() + "\"");
        verify(fotos, never()).findById(any());
    }

    // ---------- status ----------

    private static StatusPcdRequest req() { return new StatusPcdRequest(82, false, true, true); }

    @Test
    void responsavelNaoPublicaStatus() {
        assertThatThrownBy(() -> statusService().publicar(TestUsers.responsavel(2L), req()))
                .isInstanceOfSatisfying(VinculoException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.FORBIDDEN));
        verify(statusRepo, never()).save(any());
    }

    @Test
    void semResponsavelComPermissaoNadaEhGuardadoEOStatusAntigoEhApagado() {
        when(autorizacao.existeResponsavelComPermissao(1L, Permissao.STATUS_DISPOSITIVO)).thenReturn(false);
        PublicarStatusResponse r = statusService().publicar(TestUsers.pcd(1L), req());
        assertThat(r.armazenado()).isFalse();
        verify(statusRepo, never()).save(any());
        verify(statusRepo).deleteById(1L);
    }

    @Test
    void comResponsavelAutorizadoGuardaOStatusDoPcdDoToken() {
        when(autorizacao.existeResponsavelComPermissao(1L, Permissao.STATUS_DISPOSITIVO)).thenReturn(true);
        when(statusRepo.findById(1L)).thenReturn(Optional.empty());
        assertThat(statusService().publicar(TestUsers.pcd(1L), req()).armazenado()).isTrue();
        ArgumentCaptor<StatusPcd> cap = ArgumentCaptor.forClass(StatusPcd.class);
        verify(statusRepo).save(cap.capture());
        assertThat(cap.getValue().getPcdId()).isEqualTo(1L);
        assertThat(cap.getValue().getBateriaPercentual()).isEqualTo(82);
        assertThat(cap.getValue().isIaAtiva()).isTrue();
        assertThat(cap.getValue().getAtualizadoEm()).isEqualTo(LocalDateTime.of(2026, 11, 28, 15, 0));
    }

    @Test
    void conectadoDependeDaIdadeDoUltimoEnvio() {
        StatusPcd recente = StatusPcd.builder().pcdId(1L).bateriaPercentual(40).carregando(true).iaAtiva(false).localizacaoAtiva(true)
                .atualizadoEm(LocalDateTime.of(2026, 11, 28, 14, 58, 30)).build();     // 90 s atrás
        when(statusRepo.findById(1L)).thenReturn(Optional.of(recente));
        var r = statusService().consultar(1L).orElseThrow();
        assertThat(r.conectado()).isTrue();
        assertThat(r.idadeSegundos()).isEqualTo(90);
        assertThat(r.bateriaPercentual()).isEqualTo(40);

        recente.setAtualizadoEm(LocalDateTime.of(2026, 11, 28, 14, 0));                  // 1 h atrás
        var velho = statusService().consultar(1L).orElseThrow();
        assertThat(velho.conectado()).isFalse();
        assertThat(velho.bateriaPercentual()).isEqualTo(40);                              // último valor conhecido

        when(statusRepo.findById(9L)).thenReturn(Optional.empty());
        assertThat(statusService().consultar(9L)).isEmpty();
    }
}
