package com.example.demo;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class PdiController {

    @PostMapping("/processar")
    public List<String> processar(@RequestParam("arquivos") MultipartFile[] arquivos,
                                  @RequestParam("filtro") String filtro,
                                  @RequestParam(value = "param", defaultValue = "90") int param) throws IOException {
        List<String> resultados = new ArrayList<>();

        for (MultipartFile arquivo : arquivos) {
            BufferedImage img = ImageIO.read(arquivo.getInputStream());
            if (img == null) {
                System.out.println("Formato não suportado: " + arquivo.getOriginalFilename());
                continue;
            }

            BufferedImage processada = ProcessadorPDI.aplicarTransformacao(img, filtro, param);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(processada, "png", baos);
            String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
            resultados.add("data:image/png;base64," + base64);
        }
        return resultados;
    }
}