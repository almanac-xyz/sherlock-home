package com.bot.commands.reports.color;

import java.awt.*;
import org.openpdf.text.Font;

public final class Theme {
    private Theme() {}

    public static final Color BG = new Color(249, 250, 251);
    public static final Color WHITE = Color.WHITE;
    public static final Color HEADER_BG = new Color(17, 24, 39);
    public static final Color ACCENT = new Color(220, 38, 38);
    public static final Color TEXT_PRI = new Color(17, 24, 39);
    public static final Color TEXT_SEC = new Color(107, 114, 128);
    public static final Color BORDER = new Color(229, 231, 235);
    public static final Color ROW_ALT = new Color(249, 250, 251);
    public static final Color CARD_BG = new Color(243, 244, 246);
    public static final Color HEADER_ACCENT = new Color(252, 165, 165);
    public static final Color HEADER_SUB = new Color(156, 163, 175);
    public static final Color DIVIDER_COLOR = new Color(55, 65, 81);
    public static final Color BADGE_BG = new Color(254, 242, 242);
    public static final Color BADGE_TEXT = new Color(220, 38, 38);

    public static final Color JOIN_ACCENT = new Color(22, 163, 74);
    public static final Color YELLOW = new Color(255, 255, 0);
    public static final Color JOIN_BADGE_BG = new Color(240, 253, 244);
    public static final Color JOIN_BADGE_TEXT = new Color(22, 163, 74);
    public static final Color JOIN_KPI_TOP = new Color(79, 70, 229);
    public static final Color LIGHT_BLUE = new Color(165, 180, 252);

    public static final Font fHdrGuildName = new Font(Font.HELVETICA, 20, Font.BOLD, WHITE);

    public static final Font fHdrBotNameGreen = new Font(Font.HELVETICA, 8, Font.NORMAL, JOIN_ACCENT);
    public static final Font fHdrBotNameYellow = new Font(Font.HELVETICA, 8, Font.NORMAL, YELLOW);
    public static final Font fHdrBotNameRed = new Font(Font.HELVETICA, 8, Font.NORMAL, HEADER_ACCENT);
    public static final Font fHdrBotNameLightBlue = new Font(Font.HELVETICA, 8, Font.NORMAL, LIGHT_BLUE);

    public static final Font fHdrReportLbl = new Font(Font.HELVETICA, 7, Font.NORMAL, HEADER_SUB);
    public static final Font fHdrMetaVal = new Font(Font.HELVETICA, 7, Font.BOLD, WHITE);
    public static final Font fHdrReportVal = new Font(Font.HELVETICA, 9, Font.BOLD, HEADER_ACCENT);
    public static final Font fSecTitle = new Font(Font.HELVETICA, 9, Font.BOLD, TEXT_PRI);
    public static final Font fSecCnt = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXT_SEC);
    public static final Font fColHead = new Font(Font.HELVETICA, 8, Font.BOLD, TEXT_SEC);
    public static final Font fCell = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXT_PRI);
    public static final Font fCellC = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXT_PRI);
    public static final Font fEmpty = new Font(Font.HELVETICA, 8, Font.ITALIC, TEXT_SEC);
    public static final Font fBadge = new Font(Font.HELVETICA, 7, Font.BOLD, BADGE_TEXT);

}
