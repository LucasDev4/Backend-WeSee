package com.atlas.backend_atlas.service;

import com.atlas.backend_atlas.exception.ImageTooLargeException;
import com.atlas.backend_atlas.exception.InvalidImageException;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImagemPerfilValidatorTest {

    private static final int LIMITE = 1_048_576;

    private static byte[] imagem(int w, int h, String formato) throws IOException {
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) im.setRGB(x, y, (x * 7) ^ (y * 13));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(im, formato, out);
        return out.toByteArray();
    }

    @Test
    void aceitaJpegEPngReais() throws IOException {
        assertThat(ImagemPerfilValidator.validar(imagem(512, 384, "jpg"), LIMITE)).isEqualTo("image/jpeg");
        assertThat(ImagemPerfilValidator.validar(imagem(300, 300, "png"), LIMITE)).isEqualTo("image/png");
    }

    @Test
    void recusaArquivosQueSoParecemImagem() {
        assertThatThrownBy(() -> ImagemPerfilValidator.validar(null, LIMITE)).isInstanceOf(InvalidImageException.class);
        assertThatThrownBy(() -> ImagemPerfilValidator.validar(new byte[0], LIMITE)).isInstanceOf(InvalidImageException.class);
        assertThatThrownBy(() -> ImagemPerfilValidator.validar("<html>oi</html>".getBytes(), LIMITE)).isInstanceOf(InvalidImageException.class);
        byte[] semSof = new byte[200];
        semSof[0] = (byte) 0xFF; semSof[1] = (byte) 0xD8; semSof[2] = (byte) 0xFF; semSof[3] = (byte) 0xE0;
        assertThatThrownBy(() -> ImagemPerfilValidator.validar(semSof, LIMITE)).isInstanceOf(InvalidImageException.class);
    }

    @Test
    void recusaDimensoesForaDoPermitido() throws IOException {
        assertThatThrownBy(() -> ImagemPerfilValidator.validar(imagem(8, 8, "png"), LIMITE)).isInstanceOf(InvalidImageException.class);
        byte[] png = imagem(64, 64, "png");
        png[16] = 0x00; png[17] = 0x01; png[18] = (byte) 0x86; png[19] = (byte) 0xA0;   // largura 100000
        assertThatThrownBy(() -> ImagemPerfilValidator.validar(png, LIMITE)).isInstanceOf(InvalidImageException.class);
    }

    @Test
    void recusaArquivoMaiorQueOLimite() throws IOException {
        byte[] jpg = imagem(64, 64, "jpg");
        byte[] grande = Arrays.copyOf(jpg, LIMITE + 1);
        assertThatThrownBy(() -> ImagemPerfilValidator.validar(grande, LIMITE)).isInstanceOf(ImageTooLargeException.class);
    }
}
