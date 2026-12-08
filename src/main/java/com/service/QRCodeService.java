package com.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageOutputStream;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

public class QRCodeService {
    private static final int DIMENSION = 420;

    public byte[] genererPng(String token) throws IOException {
        try (ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {
            Map<EncodeHintType, ?> options = Map.of(
                    EncodeHintType.MARGIN, 4, EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            BitMatrix matrice = new QRCodeWriter().encode(token, BarcodeFormat.QR_CODE, DIMENSION, DIMENSION, options);
            // La sortie ImageIO reste en mémoire, y compris pendant l’encodage du PNG.
            try (MemoryCacheImageOutputStream image = new MemoryCacheImageOutputStream(sortie)) {
                if (!ImageIO.write(MatrixToImageWriter.toBufferedImage(matrice), "PNG", image)) {
                    throw new IOException("Encodeur PNG indisponible");
                }
            }
            return sortie.toByteArray();
        } catch (WriterException e) {
            throw new IOException("Impossible de produire le QR Code", e);
        }
    }
}
