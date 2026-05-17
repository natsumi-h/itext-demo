package com.example;

import com.itextpdf.forms.PdfAcroForm;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.licensing.base.LicenseKey;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class FillAndFlatten {
    public static final String SRC  = "outputs/acroform.pdf";
    public static final String DEST = "outputs/acroform_filled_flattened.pdf";

    public static void main(String[] args) throws IOException {
        try (InputStream license = FillAndFlatten.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }

        new File("outputs").mkdirs();
        new FillAndFlatten().manipulatePdf(SRC, DEST);
        System.out.println("PDF を生成しました: " + DEST);
    }

    protected void manipulatePdf(String src, String dest) throws IOException {
        PdfDocument pdfDoc = new PdfDocument(new PdfReader(src), new PdfWriter(dest));
        PdfAcroForm form = PdfAcroForm.getAcroForm(pdfDoc, false);

        // フィールドに値を入力
        form.getField("name").setValue("James Bond");
        form.getField("language").setValue("English");
        form.getField("experience1").setValue("Off");      // cooking: 未チェック
        form.getField("experience2").setValue("Yes");      // driving: チェック済み
        form.getField("experience3").setValue("Yes");      // software development: チェック済み
        form.getField("shift").setValue("Morning");
        form.getField("info").setValue("I was 38 years old when I became an MI6 agent.");

        // フォームをフラット化（フィールドを編集不可にする）
        form.flattenFields();

        pdfDoc.close();
    }
}
