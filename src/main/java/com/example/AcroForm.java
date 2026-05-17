package com.example;

import com.itextpdf.forms.PdfAcroForm;
import com.itextpdf.forms.fields.CheckBoxFormFieldBuilder;
import com.itextpdf.forms.fields.ChoiceFormFieldBuilder;
import com.itextpdf.forms.fields.PdfButtonFormField;
import com.itextpdf.forms.fields.PdfChoiceFormField;
import com.itextpdf.forms.fields.PdfTextFormField;
import com.itextpdf.forms.fields.PushButtonFormFieldBuilder;
import com.itextpdf.forms.fields.RadioFormFieldBuilder;
import com.itextpdf.forms.fields.TextFormFieldBuilder;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.licensing.base.LicenseKey;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

// https://kb.itextpdf.com/itext/chapter-4-making-a-pdf-interactive
public class AcroForm {
    public static final String DEST = "outputs/acroform.pdf";

    public static void main(String[] args) throws IOException {
        try (InputStream license = AcroForm.class.getClassLoader().getResourceAsStream("itextkey.json")) {
            LicenseKey.loadLicenseFile(license);
        }
        new File("outputs").mkdirs();
        new AcroForm().manipulatePdf(DEST);
        System.out.println("PDF を生成しました: " + DEST);
    }

    protected void manipulatePdf(String dest) throws IOException {
        PdfDocument pdfDoc = new PdfDocument(new PdfWriter(dest));
        Document doc = new Document(pdfDoc, PageSize.A4);
        PdfAcroForm form = PdfAcroForm.getAcroForm(pdfDoc, true);
        PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        // タイトルを追加することでページが生成される
        doc.add(new Paragraph(new Text("Application for employment").setFontSize(16))
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(40));

        PdfPage page = pdfDoc.getFirstPage();
        PdfCanvas canvas = new PdfCanvas(page);

        // ラベルを絶対座標で描画するヘルパー
        // Full name
        drawLabel(canvas, font, "Full name:", 65, 718);
        PdfTextFormField nameField = new TextFormFieldBuilder(pdfDoc, "name")
                .setWidgetRectangle(new Rectangle(165, 712, 360, 16))
                .createText();
        form.addField(nameField);

        // Native language（ラジオボタン）
        drawLabel(canvas, font, "Native language:", 65, 688);
        PdfButtonFormField radioGroup = new RadioFormFieldBuilder(pdfDoc, "language")
                .createRadioGroup();
        String[] languages = {"English", "French", "German", "Russian", "Spanish"};
        for (int i = 0; i < languages.length; i++) {
            float x = 185 + i * 72;
            radioGroup.addKid(new RadioFormFieldBuilder(pdfDoc, "language")
                    .createRadioButton(languages[i], new Rectangle(x, 682, 12, 12)));
            drawLabel(canvas, font, languages[i], x + 15, 692);
        }
        form.addField(radioGroup);

        // Experience（チェックボックス）
        drawLabel(canvas, font, "Experience in:", 65, 658);
        String[] experiences = {"cooking", "driving", "software development"};
        int[] xOffsets = {185, 255, 330};
        for (int i = 0; i < experiences.length; i++) {
            PdfButtonFormField checkField = new CheckBoxFormFieldBuilder(pdfDoc, "experience" + (i + 1))
                    .setWidgetRectangle(new Rectangle(xOffsets[i], 652, 12, 12))
                    .createCheckBox();
            form.addField(checkField);
            drawLabel(canvas, font, experiences[i], xOffsets[i] + 15, 662);
        }

        // Preferred working shift（コンボボックス）
        drawLabel(canvas, font, "Preferred working shift:", 65, 628);
        String[][] shiftOptions = {{"Any", "Any"}, {"Morning", "Morning"}, {"Evening", "Evening"}};
        PdfChoiceFormField shiftField = new ChoiceFormFieldBuilder(pdfDoc, "shift")
                .setWidgetRectangle(new Rectangle(240, 620, 120, 16))
                .setOptions(shiftOptions)
                .createComboBox();
        form.addField(shiftField);

        // Additional information（複数行テキスト）
        drawLabel(canvas, font, "Additional information:", 65, 598);
        PdfTextFormField infoField = new TextFormFieldBuilder(pdfDoc, "info")
                .setWidgetRectangle(new Rectangle(240, 540, 285, 58))
                .createMultilineText();
        form.addField(infoField);

        // RESET ボタン
        PdfButtonFormField resetButton = new PushButtonFormFieldBuilder(pdfDoc, "reset")
                .setWidgetRectangle(new Rectangle(460, 505, 65, 20))
                .setCaption("RESET")
                .createPushButton();
        form.addField(resetButton);

        canvas.release();
        doc.close();
    }

    private void drawLabel(PdfCanvas canvas, PdfFont font, String text, float x, float y) throws IOException {
        canvas.beginText()
                .setFontAndSize(font, 11)
                .moveText(x, y)
                .showText(text)
                .endText();
    }
}
