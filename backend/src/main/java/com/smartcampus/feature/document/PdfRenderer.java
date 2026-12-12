package com.smartcampus.feature.document;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.smartcampus.common.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;

/** Draws the college-approved ID card and bus pass templates, plus simple tabular reports. */
@Component
@RequiredArgsConstructor
public class PdfRenderer {
    private static final Color INK = new Color(0x17, 0x23, 0x3B);
    private static final Color TEAL = new Color(0x0F, 0x8B, 0x8D);
    private static final Color GREY = new Color(0x5B, 0x65, 0x73);

    private final QrService qr;
    private final FileStorageService storage;
    @Value("${app.college-name}") private String collegeName;

    public record CardData(String idLabel, String idNumber, String name, String registrationNumber, String department,
                           String className, String validity, String qrUrl, String photoFile,
                           String studentSignatureFile, String hodSignatureFile, String route) {}

    public byte[] idCard(CardData d) {
        return draw("STUDENT IDENTITY CARD", d, true);
    }

    public byte[] busPass(CardData d) {
        return draw("BUS PASS", d, false);
    }

    private byte[] draw(String title, CardData d, boolean idCard) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(new Rectangle(340, 215), 0, 0, 0, 0);
            PdfWriter w = PdfWriter.getInstance(doc, out);
            doc.open();
            PdfContentByte cb = w.getDirectContent();
            BaseFont bold = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, false);
            BaseFont reg = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, false);

            cb.setColorFill(INK);
            cb.rectangle(0, 172, 340, 43);
            cb.fill();
            text(cb, bold, 13, 170, 197, PdfContentByte.ALIGN_CENTER, Color.WHITE, collegeName);
            text(cb, reg, 8, 170, 180, PdfContentByte.ALIGN_CENTER, Color.WHITE, d.department() + "  |  " + title);
            cb.setColorStroke(TEAL);
            cb.setLineWidth(2);
            cb.rectangle(1, 1, 338, 213);
            cb.stroke();

            float y = 156;
            y = line(cb, bold, reg, "Name", d.name(), y);
            y = line(cb, bold, reg, "Reg. No", d.registrationNumber(), y);
            y = line(cb, bold, reg, "Class", d.className(), y);
            if (d.route() != null) y = line(cb, bold, reg, "Route", d.route(), y);
            y = line(cb, bold, reg, d.idLabel(), d.idNumber(), y);
            line(cb, bold, reg, "Valid", d.validity(), y);

            image(cb, d.photoFile(), 250, 100, 78, 62);
            cb.setColorStroke(GREY);
            cb.setLineWidth(0.5f);
            cb.rectangle(250, 100, 78, 62);
            cb.stroke();

            Image q = Image.getInstance(qr.png(d.qrUrl(), 160));
            q.scaleToFit(48, 48);
            q.setAbsolutePosition(146, 10);
            cb.addImage(q);

            if (idCard) {
                image(cb, d.studentSignatureFile(), 14, 22, 100, 24);
                image(cb, d.hodSignatureFile(), 232, 22, 100, 24);
                cb.setColorStroke(GREY);
                cb.moveTo(14, 20); cb.lineTo(114, 20); cb.moveTo(232, 20); cb.lineTo(330, 20);
                cb.stroke();
                text(cb, reg, 7, 64, 11, PdfContentByte.ALIGN_CENTER, GREY, "Student signature");
                text(cb, reg, 7, 281, 11, PdfContentByte.ALIGN_CENTER, GREY, "HOD signature");
            } else {
                text(cb, reg, 7, 170, 3, PdfContentByte.ALIGN_CENTER, GREY, "Scan the QR code to verify this pass");
            }
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("PDF generation failed", e);
        }
    }

    private float line(PdfContentByte cb, BaseFont bold, BaseFont reg, String label, String value, float y) {
        text(cb, reg, 8, 14, y, PdfContentByte.ALIGN_LEFT, GREY, label);
        text(cb, bold, 9, 62, y, PdfContentByte.ALIGN_LEFT, INK, value == null ? "-" : trim(value, 30));
        return y - 14;
    }

    private void image(PdfContentByte cb, String file, float x, float y, float w, float h) {
        byte[] b = storage.bytesOrNull(file);
        if (b == null) return;
        try {
            Image img = Image.getInstance(b);
            img.scaleToFit(w, h);
            img.setAbsolutePosition(x, y);
            cb.addImage(img);
        } catch (Exception ignored) { /* unreadable image: leave the slot empty */ }
    }

    private void text(PdfContentByte cb, BaseFont f, float size, float x, float y, int align, Color c, String s) {
        cb.beginText();
        cb.setColorFill(c);
        cb.setFontAndSize(f, size);
        cb.showTextAligned(align, s, x, y, 0);
        cb.endText();
    }

    private String trim(String s, int max) { return s.length() <= max ? s : s.substring(0, max - 1) + "."; }

    /** Simple A4 table report. */
    public byte[] table(String title, List<String> headers, List<List<String>> rows) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph(collegeName, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            doc.add(new Paragraph(title, FontFactory.getFont(FontFactory.HELVETICA, 11)));
            doc.add(new Paragraph(" "));
            PdfPTable t = new PdfPTable(headers.size());
            t.setWidthPercentage(100);
            headers.forEach(h -> {
                PdfPCell c = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
                c.setBackgroundColor(INK);
                t.addCell(c);
            });
            rows.forEach(r -> r.forEach(v -> t.addCell(new PdfPCell(new Phrase(v == null ? "" : v, FontFactory.getFont(FontFactory.HELVETICA, 9))))));
            doc.add(t);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("PDF generation failed", e);
        }
    }
}
