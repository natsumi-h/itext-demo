package com.example;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.ReaderProperties;
import com.itextpdf.licensing.base.LicenseKey;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class RemovePassword {
    public static final String SRC  = "outputs/acroform_secured.pdf";
    public static final String DEST = "outputs/acroform_no_password.pdf";

    public static void main(String[] args) throws IOException {
        try (InputStream license = RemovePassword.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }

        new File("outputs").mkdirs();
        new RemovePassword().manipulatePdf(SRC, DEST);
        System.out.println("パスワードを解除しました: " + DEST);
    }

    protected void manipulatePdf(String src, String dest) throws IOException {
        // オーナーパスワードで開く（ユーザーパスワードでは暗号化解除の権限がない）
        ReaderProperties readerProps = new ReaderProperties()
                .setPassword(DocumentSecurity.OWNER_PASSWORD);

        // PdfWriter に暗号化設定を渡さずに保存 → パスワードなしで出力される
        PdfDocument pdfDoc = new PdfDocument(
                new PdfReader(src, readerProps),
                new PdfWriter(dest)
        );
        pdfDoc.close();
    }
}
