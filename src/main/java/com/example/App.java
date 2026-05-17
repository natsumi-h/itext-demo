package com.example;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.licensing.base.LicenseKey;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class App {
    public static void main(String[] args) throws IOException {
        try (InputStream license = App.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }

        new File("outputs").mkdirs();
        String outputPath = "outputs/output.pdf";
        try (PdfDocument pdf = new PdfDocument(new PdfWriter(outputPath));
             Document document = new Document(pdf)) {
            document.add(new Paragraph("iText セットアップ成功！"));
        }

        System.out.println("PDF を生成しました: " + outputPath);
    }
}
