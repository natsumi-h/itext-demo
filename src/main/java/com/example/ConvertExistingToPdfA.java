package com.example;

import com.itextpdf.kernel.pdf.PdfAConformance;
import com.itextpdf.kernel.pdf.PdfOutputIntent;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.licensing.base.LicenseKey;
import com.itextpdf.pdfa.PdfADocument;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class ConvertExistingToPdfA {
    public static final String SRC  = "outputs/acroform.pdf";
    public static final String DEST = "outputs/acroform_pdfa.pdf";

    public static void main(String[] args) throws IOException {
        try (InputStream license = ConvertExistingToPdfA.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }

        new File("outputs").mkdirs();
        new ConvertExistingToPdfA().manipulatePdf(SRC, DEST);
    }

    protected void manipulatePdf(String src, String dest) throws IOException {
        InputStream iccStream = ConvertExistingToPdfA.class.getClassLoader()
                .getResourceAsStream("sRGB.icc");
        PdfOutputIntent outputIntent = new PdfOutputIntent(
                "Custom", "", "https://www.color.org",
                "sRGB IEC61966-2.1", iccStream
        );

        try {
            // PdfReader + PdfWriter のコンストラクタは既存 PDF/A ドキュメントの
            // 読み込み専用。OutputIntent は addOutputIntent() で後から追加する
            PdfADocument pdfDoc = new PdfADocument(
                    new PdfReader(src),
                    new PdfWriter(dest)
            );
            pdfDoc.addOutputIntent(outputIntent);
            pdfDoc.close();
            System.out.println("✅ 変換成功: " + dest);
        } catch (Exception e) {
            System.out.println("❌ 変換失敗: " + e.getMessage());
        }
    }
}
