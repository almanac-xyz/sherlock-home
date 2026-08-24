package com.bot.utils.components;

import org.openpdf.text.Chunk;
import org.openpdf.text.Font;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;

import java.awt.*;

public class StatusBarComponent {

    public PdfPTable statusBar(Color textSec, Color white, Color border, Color accent) {

        PdfPTable statusBar = new PdfPTable(4);
        statusBar.setWidthPercentage(100);

        String[][] statusItems = {
                {"Scan", "Complete"},
                {"Activity AI", "Enabled"},
                {"Data Sync", "OK"},
                {"Version", "1.0"}
        };
        for (String[] item : statusItems) {
            Font fKey = new Font(Font.HELVETICA, 8, Font.NORMAL, textSec);
            Font fVal = new Font(Font.HELVETICA, 8, Font.BOLD,   new Color(5, 150, 105));

            Phrase statPh = new Phrase();
            statPh.add(new Chunk(item[0] + "  ", fKey));
            statPh.add(new Chunk(item[1], fVal));

            PdfPCell sc = new PdfPCell(new Paragraph(statPh));
            sc.setBackgroundColor(white);
            sc.setBorderColor(border); sc.setBorderWidth(0.4f);
            sc.setBorder(org.openpdf.text.Rectangle.BOX | Rectangle.TOP);
            sc.setBorderWidthTop(1.5f); sc.setBorderColorTop(accent);
            sc.setPadding(8); sc.setPaddingLeft(12);
            statusBar.addCell(sc);
        }

        return statusBar;
    };

}
