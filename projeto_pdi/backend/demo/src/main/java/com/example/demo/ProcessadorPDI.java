package com.example.demo;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Random;

public class ProcessadorPDI {

    public static BufferedImage aplicarTransformacao(BufferedImage imagem, String filtroNome, int param) {
        switch (filtroNome.toLowerCase()) {
            case "nitidez": return executarConvolucao(imagem, new int[]{0, -1, 0, -1, 5, -1, 0, -1, 0});
            case "laplace": return executarConvolucao(imagem, new int[]{0, 1, 0, 1, -4, 1, 0, 1, 0});
            case "sobel":   return executarConvolucao(imagem, new int[]{-1, 0, 1, -2, 0, 2, -1, 0, 1});
            case "rotacionar": return rotacionarImagem(imagem, param);
            case "redimensionar": return redimensionarImagem(imagem, param);
            case "ruido_salt_pepper": return adicionarRuidoSaltPepper(imagem, param);
            case "filtro_media": return aplicarFiltroMedia(imagem);
            case "filtro_mediana": return aplicarFiltroMediana(imagem);
            default: return imagem;
        }
    }

    private static BufferedImage aplicarFiltroMediana(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage saida = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                int[] r = new int[9];
                int[] g = new int[9];
                int[] b = new int[9];
                int k = 0;


                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        Color c = new Color(img.getRGB(x + j, y + i));
                        r[k] = c.getRed();
                        g[k] = c.getGreen();
                        b[k] = c.getBlue();
                        k++;
                    }
                }


                Arrays.sort(r);
                Arrays.sort(g);
                Arrays.sort(b);

                saida.setRGB(x, y, new Color(r[4], g[4], b[4]).getRGB());
            }
        }
        return saida;
    }

    private static BufferedImage executarConvolucao(BufferedImage imagem, int[] mascara) {
        int width = imagem.getWidth();
        int height = imagem.getHeight();
        BufferedImage saida = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                int r = calcularCanal(imagem, x, y, mascara, 16);
                int g = calcularCanal(imagem, x, y, mascara, 8);
                int b = calcularCanal(imagem, x, y, mascara, 0);
                saida.setRGB(x, y, (r << 16) | (g << 8) | b);
            }
        }
        return saida;
    }

    private static int calcularCanal(BufferedImage img, int x, int y, int[] f, int shift) {
        int total = 0;
        int k = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int pixel = img.getRGB(x + j, y + i);
                int valor = (pixel >> shift) & 0xFF;
                total += valor * f[k++];
            }
        }
        return Math.min(Math.max(total, 0), 255);
    }

    private static BufferedImage rotacionarImagem(BufferedImage img, int graus) {
        double rads = Math.toRadians(graus);
        double sin = Math.abs(Math.sin(rads)), cos = Math.abs(Math.cos(rads));
        int w = img.getWidth(), h = img.getHeight();
        int newW = (int) Math.floor(w * cos + h * sin);
        int newH = (int) Math.floor(h * cos + w * sin);

        BufferedImage rot = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = rot.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        AffineTransform at = new AffineTransform();
        at.translate((newW - w) / 2.0, (newH - h) / 2.0);
        at.rotate(rads, w / 2.0, h / 2.0);
        g2d.setTransform(at);
        g2d.drawImage(img, 0, 0, null);
        g2d.dispose();
        return rot;
    }

    private static BufferedImage redimensionarImagem(BufferedImage img, int pct) {
        int newW = Math.max(1, (img.getWidth() * pct) / 100);
        int newH = Math.max(1, (img.getHeight() * pct) / 100);
        Image tmp = img.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
        BufferedImage redim = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = redim.createGraphics();
        g2d.drawImage(tmp, 0, 0, null);
        g2d.dispose();
        return redim;
    }

    private static BufferedImage adicionarRuidoSaltPepper(BufferedImage img, int intensidade) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage saida = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Random random = new Random();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = random.nextInt(100);
                if (r < intensidade / 2) {
                    saida.setRGB(x, y, 0x000000);
                } else if (r < intensidade) {
                    saida.setRGB(x, y, 0xFFFFFF);
                } else {
                    saida.setRGB(x, y, img.getRGB(x, y));
                }
            }
        }
        return saida;
    }

    private static BufferedImage aplicarFiltroMedia(BufferedImage img) {
        return executarFiltroMediaManual(img);
    }

    private static BufferedImage executarFiltroMediaManual(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage saida = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                int somaR = 0, somaG = 0, somaB = 0;
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        Color c = new Color(img.getRGB(x + j, y + i));
                        somaR += c.getRed();
                        somaG += c.getGreen();
                        somaB += c.getBlue();
                    }
                }
                saida.setRGB(x, y, new Color(somaR/9, somaG/9, somaB/9).getRGB());
            }
        }
        return saida;
    }
}