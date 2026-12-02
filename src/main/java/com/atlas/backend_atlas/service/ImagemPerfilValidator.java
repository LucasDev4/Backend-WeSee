package com.atlas.backend_atlas.service;

import com.atlas.backend_atlas.exception.ImageTooLargeException;
import com.atlas.backend_atlas.exception.InvalidImageException;

/**
 * Valida a foto de perfil SEM decodificá-la (não depende de bibliotecas de imagem nem de código nativo): confere o tamanho,
 * a assinatura do arquivo (JPEG ou PNG) e as dimensões lidas do cabeçalho. Bytes que só "parecem" imagem são recusados.
 */
public final class ImagemPerfilValidator {

    public static final int DIMENSAO_MINIMA = 16;
    public static final int DIMENSAO_MAXIMA = 4096;

    private ImagemPerfilValidator() {}

    /** @return o content-type detectado ("image/jpeg" ou "image/png"). */
    public static String validar(byte[] b, int maxBytes) {
        if (b == null || b.length == 0) {
            throw new InvalidImageException("Nenhuma imagem foi enviada.");
        }
        if (b.length > maxBytes) {
            throw new ImageTooLargeException("A foto excede o tamanho máximo de " + (maxBytes / 1024) + " KB.");
        }
        int[] wh;
        String tipo;
        if (ehPng(b)) {
            tipo = "image/png";
            wh = dimensoesPng(b);
        } else if (ehJpeg(b)) {
            tipo = "image/jpeg";
            wh = dimensoesJpeg(b);
        } else {
            throw new InvalidImageException("Formato de imagem não suportado. Envie uma foto JPEG ou PNG.");
        }
        if (wh == null || wh[0] < DIMENSAO_MINIMA || wh[1] < DIMENSAO_MINIMA
                || wh[0] > DIMENSAO_MAXIMA || wh[1] > DIMENSAO_MAXIMA) {
            throw new InvalidImageException("Imagem inválida ou com dimensões fora do permitido.");
        }
        return tipo;
    }

    private static boolean ehPng(byte[] b) {
        return b.length >= 24 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A
                && b[12] == 'I' && b[13] == 'H' && b[14] == 'D' && b[15] == 'R';   // 1º bloco de um PNG é sempre o IHDR
    }

    private static boolean ehJpeg(byte[] b) {
        return b.length >= 4 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
    }

    /** IHDR: largura e altura (4 bytes cada, big-endian) logo após a assinatura e o cabeçalho do bloco. */
    private static int[] dimensoesPng(byte[] b) {
        long w = u32(b, 16);
        long h = u32(b, 20);
        if (w > Integer.MAX_VALUE || h > Integer.MAX_VALUE) return null;
        return new int[]{(int) w, (int) h};
    }

    /** Percorre os segmentos até o primeiro SOFn (quadro), que traz altura e largura. */
    private static int[] dimensoesJpeg(byte[] b) {
        int i = 2;
        while (i + 3 < b.length) {
            if ((b[i] & 0xFF) != 0xFF) return null;
            int marker = b[i + 1] & 0xFF;
            if (marker == 0xFF) { i++; continue; }                                   // bytes de preenchimento
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) { i += 2; continue; }  // marcadores sem tamanho
            if (marker == 0xD9 || marker == 0xDA) return null;                       // fim / dados da imagem sem ter achado o SOF
            int len = ((b[i + 2] & 0xFF) << 8) | (b[i + 3] & 0xFF);
            if (len < 2) return null;
            boolean sof = marker >= 0xC0 && marker <= 0xCF && marker != 0xC4 && marker != 0xC8 && marker != 0xCC;
            if (sof) {
                if (i + 9 > b.length) return null;
                int h = ((b[i + 5] & 0xFF) << 8) | (b[i + 6] & 0xFF);
                int w = ((b[i + 7] & 0xFF) << 8) | (b[i + 8] & 0xFF);
                return new int[]{w, h};
            }
            i += 2 + len;
        }
        return null;
    }

    private static long u32(byte[] b, int off) {
        return ((long) (b[off] & 0xFF) << 24) | ((b[off + 1] & 0xFF) << 16) | ((b[off + 2] & 0xFF) << 8) | (b[off + 3] & 0xFF);
    }
}
