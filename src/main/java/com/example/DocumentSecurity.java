package com.example;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.EncryptionConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.extgstate.PdfExtGState;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.WriterProperties;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.licensing.base.LicenseKey;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class DocumentSecurity {
    public static final String SRC  = "outputs/acroform_filled_flattened.pdf";
    public static final String DEST = "outputs/acroform_secured.pdf";

    // ユーザーパスワード: PDF を開くために必要
    public static final byte[] USER_PASSWORD  = "user123".getBytes();
    // オーナーパスワード: 印刷・編集などの権限を制御する
    public static final byte[] OWNER_PASSWORD = "owner456".getBytes();

    public static void main(String[] args) throws IOException {
        try (InputStream license = DocumentSecurity.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }

        new File("outputs").mkdirs();
        new DocumentSecurity().manipulatePdf(SRC, DEST);
        System.out.println("PDF を生成しました: " + DEST);
        System.out.println("ユーザーパスワード : user123");
        System.out.println("オーナーパスワード : owner456");
    }

    protected void manipulatePdf(String src, String dest) throws IOException {
        // パスワードと暗号化の設定
        WriterProperties writerProps = new WriterProperties()
                .setStandardEncryption(
                        USER_PASSWORD,
                        OWNER_PASSWORD,
                        EncryptionConstants.ALLOW_PRINTING,   // 印刷は許可
                        EncryptionConstants.ENCRYPTION_AES_256
                );

        PdfDocument pdfDoc = new PdfDocument(new PdfReader(src), new PdfWriter(dest, writerProps));
        PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

        // 全ページに透かし（ウォーターマーク）を追加
        for (int i = 1; i <= pdfDoc.getNumberOfPages(); i++) {
            PdfPage page = pdfDoc.getPage(i);
            float width  = page.getPageSize().getWidth();
            float height = page.getPageSize().getHeight();

            PdfCanvas canvas = new PdfCanvas(page);

            // 透明度を 30% に設定
            PdfExtGState gs = new PdfExtGState().setFillOpacity(0.3f);

            canvas.saveState()
                    .setExtGState(gs)
                    .beginText()
                    .setFontAndSize(font, 60)
                    // 45度回転して中央に配置
                    .setTextMatrix(
                            (float) Math.cos(Math.PI / 4), (float) Math.sin(Math.PI / 4),
                            (float) -Math.sin(Math.PI / 4), (float) Math.cos(Math.PI / 4),
                            width / 4, height / 4
                    )
                    .showText("CONFIDENTIAL")
                    .endText()
                    .restoreState();

            canvas.release();
        }

        pdfDoc.close();
    }
}
