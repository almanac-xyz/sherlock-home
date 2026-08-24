package com.bot.utils.components;

import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfContentByte;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfWriter;

import java.awt.*;

public class PdfPageBackground extends PdfPageEventHelper {

    private final Color bg;
    private final Color white;
    private final Color border;
    private final Color textSec;
    private final String footerLeft;

    public PdfPageBackground(Color bg, Color white, Color border, Color textSec, String footerLeft) {
        this.bg = bg;
        this.white = white;
        this.border = border;
        this.textSec = textSec;
        this.footerLeft = footerLeft;
    }

    public PdfPageBackground(Color bg, Color white, Color border, Color textSec) {
        this(bg, white, border, textSec, "Almanac Metrics Engine  ·  Premium Analytics");
    }

    @Override
    public void onStartPage(PdfWriter w, Document doc) {
        PdfContentByte cb = w.getDirectContentUnder();
        float pw = doc.getPageSize().getWidth();
        float ph = doc.getPageSize().getHeight();
        cb.setColorFill(bg);
        cb.rectangle(0, 0, pw, ph);
        cb.fill();
        cb.setColorFill(white);
        cb.rectangle(0, 0, pw, 30);
        cb.fill();
    }

    @Override
    public void onEndPage(PdfWriter w, Document doc) {
        try {
            PdfContentByte cb = w.getDirectContent();
            float pw = doc.getPageSize().getWidth();
            BaseFont bf = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, false);
            cb.setColorStroke(border);
            cb.setLineWidth(0.4f);
            cb.moveTo(45, 30);
            cb.lineTo(pw - 45, 30);
            cb.stroke();
            cb.setColorFill(textSec);
            cb.beginText();
            cb.setFontAndSize(bf, 7);
            cb.showTextAligned(Element.ALIGN_LEFT, footerLeft, 45, 11, 0);
            cb.showTextAligned(Element.ALIGN_RIGHT, "Página " + w.getPageNumber(), pw - 45, 11, 0);
            cb.endText();
        } catch (Exception ignored) {}
    }
}
