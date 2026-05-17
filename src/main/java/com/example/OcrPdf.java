package com.example;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.licensing.base.LicenseKey;
import com.itextpdf.pdfocr.OcrPdfCreator;
import com.itextpdf.pdfocr.tesseract4.Tesseract4ExecutableOcrEngine;
import com.itextpdf.pdfocr.tesseract4.Tesseract4OcrEngineProperties;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;

public class OcrPdf {

    // Tesseract の学習データ（tessdata）フォルダのパス
    //   Apple Silicon Mac（Homebrew）: /opt/homebrew/share/tessdata
    //   Intel Mac（Homebrew）        : /usr/local/share/tessdata
    private static final String TESS_DATA_PATH = "/usr/local/share/tessdata";

    public static void main(String[] args) throws IOException {
        try (InputStream license = OcrPdf.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }

        new File("outputs").mkdirs();

        // 日本語スキャン画像 → テキスト検索可能な PDF に変換
        ocr("outputs/scanned.jpg", "outputs/ocr_scanned.pdf", "jpn");

        // 英語スキャン画像 → テキスト検索可能な PDF に変換
        ocr("outputs/en_scanned.png", "outputs/en_scanned_ocr.pdf", "eng");
    }

    private static void ocr(String src, String dest, String... langs) throws IOException {
        Tesseract4OcrEngineProperties props = new Tesseract4OcrEngineProperties();
        props.setPathToTessData(new File(TESS_DATA_PATH));
        props.setLanguages(Arrays.asList(langs));

        Tesseract4ExecutableOcrEngine engine = new Tesseract4ExecutableOcrEngine(props);
        OcrPdfCreator ocrPdfCreator = new OcrPdfCreator(engine);

        try (PdfWriter writer = new PdfWriter(dest)) {
            ocrPdfCreator.createPdf(Collections.singletonList(new File(src)), writer).close();
        }

        System.out.println("OCR 完了: " + src + " → " + dest);
    }
}
