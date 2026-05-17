package com.example;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.licensing.base.LicenseKey;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

// https://kb.itextpdf.com/itext/chapter-1-introducing-basic-building-blocks
public class HelloWorld {
    public static final String DEST = "outputs/hello_world.pdf";

    public static void main(String[] args) throws IOException {
        try (InputStream license = HelloWorld.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }

        new File("outputs").mkdirs();
        new HelloWorld().manipulatePdf(DEST);
        System.out.println("PDF を生成しました: " + DEST);
    }

    protected void manipulatePdf(String dest) throws IOException {
        PdfWriter writer = new PdfWriter(dest);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        document.add(new Paragraph("Hello World!"));
        document.close();
    }
}
