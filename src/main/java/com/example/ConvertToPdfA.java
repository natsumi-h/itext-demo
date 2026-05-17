package com.example;

import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.font.PdfFontFactory.EmbeddingStrategy;
import com.itextpdf.kernel.pdf.PdfAConformance;
import com.itextpdf.kernel.pdf.PdfOutputIntent;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.licensing.base.LicenseKey;
import com.itextpdf.pdfa.PdfADocument;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class ConvertToPdfA {
    public static void main(String[] args) throws IOException {
        try (InputStream license = ConvertToPdfA.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }

        new File("outputs").mkdirs();

        // 試行する PDF/A 準拠レベルの一覧
        PdfAConformance[] levels = {
            PdfAConformance.PDF_A_1B,
            PdfAConformance.PDF_A_1A,
            PdfAConformance.PDF_A_2B,
            PdfAConformance.PDF_A_2A,
            PdfAConformance.PDF_A_3B,
            PdfAConformance.PDF_A_3A,
            PdfAConformance.PDF_A_4,
        };

        for (PdfAConformance level : levels) {
            String destFileName = "outputs/pdfa_" + level.toString().replace("/", "_").replace("-", "_") + ".pdf";
            try {
                new ConvertToPdfA().createPdfA(level, destFileName);
                System.out.println("✅ " + level + " → 成功: " + destFileName);
            } catch (Exception e) {
                System.out.println("❌ " + level + " → 失敗: " + e.getMessage());
            }
        }
    }

    protected void createPdfA(PdfAConformance conformance, String dest) throws IOException {
        // ICC カラープロファイルを読み込む（PDF/A の必須要件）
        InputStream iccStream = ConvertToPdfA.class.getClassLoader().getResourceAsStream("sRGB.icc");
        PdfOutputIntent outputIntent = new PdfOutputIntent(
                "Custom", "", "https://www.color.org",
                "sRGB IEC61966-2.1", iccStream
        );

        PdfADocument pdfDoc = new PdfADocument(
                new PdfWriter(dest),
                conformance,
                outputIntent
        );

        // PDF/A-xA はアクセシビリティのためにタグ付きPDFが必要
        boolean isAccessibility = conformance.toString().endsWith("A");
        if (isAccessibility) {
            pdfDoc.setTagged();
        }

        Document doc = new Document(pdfDoc);

        // PDF/A はフォントファイルを埋め込む必要がある（Helvetica 等の標準フォントは不可）
        PdfFont font = PdfFontFactory.createFont(
                "src/main/resources/arial.ttf",
                EmbeddingStrategy.FORCE_EMBEDDED
        );

        doc.add(new Paragraph("PDF/A Conformance: " + conformance)
                .setFont(font)
                .setFontSize(16)
                .setTextAlignment(TextAlignment.CENTER));

        doc.add(new Paragraph(
                "This document conforms to the " + conformance + " standard.\n" +
                "All fonts are embedded and an ICC color profile is specified.")
                .setFont(font)
                .setFontSize(12));

        doc.close();
    }
}
