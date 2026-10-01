package com.bot.commands.reports;

import com.bot.entity.SubscriptionEntity;
import com.bot.repository.PlayerRepository;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.bot.utils.components.CaptureIconGuildImg;
import com.bot.utils.components.PdfPageBackground;
import com.bot.utils.components.StatusBarComponent;
import com.bot.utils.filter.FilterInativos;
import com.bot.utils.permissions.HasPermission;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.utils.FileUpload;
import org.openpdf.text.*;
import org.openpdf.text.Font;
import org.openpdf.text.Image;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.*;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class MemberInactivePdf extends SlashCommand {

    private final PlayerRepository playerRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final RoleRepository roleRepository;
    private final ServerRepository serverRepository;

    public MemberInactivePdf(PlayerRepository playerRepository, SubscriptionRepository subscriptionRepository, RoleRepository roleRepository, ServerRepository serverRepository) {
        this.name = "pdf-inactive-members";
        this.help = "Generates a PDF report of inactive members, grouped by time offline (5, 15, 30 and 90+ days).";
        this.playerRepository = playerRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.roleRepository = roleRepository;
        this.serverRepository = serverRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        slashCommandEvent.deferReply(true).queue();

        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Components components = new Components();
        HasPermission hasPermission = new HasPermission(roleRepository, serverRepository, subscriptionRepository);

        if(hasPermission.hasPermissionCommand(slashCommandEvent) == false) {
            EmbedBuilder embed = components.notice("#FF0000", "You do not have permission to run this command.");
            slashCommandEvent.getHook().editOriginalEmbeds(embed.build()).queue();
            return;
        }

        FilterInativos filterOff = new FilterInativos(playerRepository);
        Optional<SubscriptionEntity> subscription = subscriptionRepository.findSubscriptionEntitiesByGuildId(guildId);

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm");

        // ══════════════════════════════════════════════════════════
        // PALETA — Editorial Minimalismo
        // ══════════════════════════════════════════════════════════
        final Color BG = new Color(249, 250, 251);
        final Color WHITE = Color.WHITE;
        final Color HEADER_BG = new Color(17, 24, 39);
        final Color ACCENT = new Color(79, 70, 229);
        final Color TEXT_PRI = new Color(17, 24, 39);
        final Color TEXT_SEC = new Color(107, 114, 128);
        final Color BORDER = new Color(229, 231, 235);
        final Color ROW_ALT = new Color(249, 250, 251);
        final Color CARD_BG = new Color(243, 244, 246);

        final Color BADGE_OFF_BG = new Color(254, 242, 242);
        final Color BADGE_OFF_TEXT = new Color(220, 38, 38);
        final Color BADGE_ON_BG = new Color(240, 253, 244);
        final Color BADGE_ON_TEXT = new Color(5, 150, 105);

        final Color HEADER_ACCENT = new Color(165, 180, 252);  // indigo claro
        final Color HEADER_SUB = new Color(156, 163, 175);   // cinza suave
        final Color DIVIDER_COLOR = new Color(55, 65, 81);   // linha separadora no header

        final Color[] SEC_ACCENTS = {
                new Color(220, 38, 38),
                new Color(217, 119, 6),
                new Color(79, 70, 229),
                new Color(5, 150, 105),
        };

        // ── Fontes ────────────────────────────────────────────────
        final Font fHdrGuildName = new Font(Font.HELVETICA, 20, Font.BOLD, WHITE);
        final Font fHdrBotName = new Font(Font.HELVETICA, 8, Font.NORMAL, HEADER_ACCENT);
        final Font fHdrReportLbl = new Font(Font.HELVETICA, 7, Font.NORMAL, HEADER_SUB);
        final Font fHdrReportVal = new Font(Font.HELVETICA, 9, Font.BOLD, HEADER_ACCENT);
        final Font fHdrMeta = new Font(Font.HELVETICA, 7, Font.NORMAL, HEADER_SUB);
        final Font fHdrMetaVal = new Font(Font.HELVETICA, 7, Font.BOLD, WHITE);
        final Font fMetaKey = new Font(Font.HELVETICA, 8, Font.BOLD, TEXT_PRI);
        final Font fSecTitle = new Font(Font.HELVETICA, 9, Font.BOLD, TEXT_PRI);
        final Font fSecCnt = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXT_SEC);
        final Font fColHead = new Font(Font.HELVETICA, 8, Font.BOLD, TEXT_SEC);
        final Font fCell = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXT_PRI);
        final Font fCellC = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXT_PRI);
        final Font fEmpty = new Font(Font.HELVETICA, 8, Font.ITALIC, TEXT_SEC);
        final Font fFooter = new Font(Font.HELVETICA, 7, Font.NORMAL, TEXT_SEC);

        String temDir = System.getProperty("java.io.tmpdir");
        File outputFile = new File(temDir, guildId + "_" + System.currentTimeMillis() + "inactive.pdf");

        try {
            Document document = new Document(PageSize.A4, 45, 45, 22, 40);
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(outputFile));

            // ── Page background + footer ──────────────────────────
            writer.setPageEvent(new PdfPageBackground(BG, WHITE, BORDER, TEXT_SEC));

            document.open();

            float DW = document.getPageSize().getWidth()
                    - document.leftMargin() - document.rightMargin();

            // ════════════════════════════════════════════════════════
            // HEADER REFORMULADO
            // ════════════════════════════════════════════════════════

            // -- Tenta baixar o ícone da guilda ----------------------
            CaptureIconGuildImg captureIconGuildImg = new CaptureIconGuildImg();
            Image guildIcon = captureIconGuildImg.captureIconGuildImg(slashCommandEvent);

            // -- Bloco de nome + bot (coluna esquerda do header) -----
            PdfPTable headerTable = new PdfPTable(new float[]{0.12f, 0.55f, 0.33f});
            headerTable.setWidthPercentage(100);

            PdfPCell iconCell = new PdfPCell(guildIcon, false);
            iconCell.setBackgroundColor(HEADER_BG);
            iconCell.setBorder(Rectangle.NO_BORDER);
            iconCell.setPaddingLeft(16);
            iconCell.setPaddingTop(14);
            iconCell.setPaddingBottom(14);
            iconCell.setPaddingRight(0);
            iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            iconCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            headerTable.addCell(iconCell);

            // Célula central: nome da guilda + bot label
            Paragraph guildBlock = new Paragraph();
            guildBlock.add(new Chunk(slashCommandEvent.getGuild().getName(), fHdrGuildName));
            guildBlock.add(Chunk.NEWLINE);
            Phrase botLine = new Phrase();
            botLine.add(new Chunk("  Sherlock-Home  ·  Inactivity Report", fHdrBotName));
            guildBlock.add(botLine);
            guildBlock.setLeading(0, 1.4f);

            PdfPCell titleCell = new PdfPCell(guildBlock);
            titleCell.setBackgroundColor(HEADER_BG);
            titleCell.setBorder(Rectangle.NO_BORDER);
            titleCell.setPaddingLeft(guildIcon != null ? 12 : 16);
            titleCell.setPaddingTop(14);
            titleCell.setPaddingBottom(14);
            titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            headerTable.addCell(titleCell);

            PdfPTable metaInner = new PdfPTable(1);
            metaInner.setWidthPercentage(100);

            // Linha: "GERADO EM"
            Paragraph metaDateLbl = new Paragraph("GERADO EM", fHdrReportLbl);
            metaDateLbl.setAlignment(Element.ALIGN_RIGHT);
            PdfPCell mLbl1 = new PdfPCell(metaDateLbl);
            mLbl1.setBackgroundColor(HEADER_BG); mLbl1.setBorder(Rectangle.NO_BORDER);
            mLbl1.setPaddingRight(16); mLbl1.setPaddingTop(10); mLbl1.setPaddingBottom(1);
            mLbl1.setHorizontalAlignment(Element.ALIGN_RIGHT);
            metaInner.addCell(mLbl1);

            Paragraph metaDateVal = new Paragraph(now.format(fmt), fHdrMetaVal);
            metaDateVal.setAlignment(Element.ALIGN_RIGHT);
            PdfPCell mVal1 = new PdfPCell(metaDateVal);
            mVal1.setBackgroundColor(HEADER_BG); mVal1.setBorder(Rectangle.NO_BORDER);
            mVal1.setPaddingRight(16); mVal1.setPaddingTop(0); mVal1.setPaddingBottom(6);
            mVal1.setHorizontalAlignment(Element.ALIGN_RIGHT);
            metaInner.addCell(mVal1);

            // Separador interno no header
            PdfPCell mSep = new PdfPCell(new Phrase(""));
            mSep.setBackgroundColor(DIVIDER_COLOR);
            mSep.setBorder(Rectangle.NO_BORDER);
            mSep.setFixedHeight(1f);
            metaInner.addCell(mSep);

            // Linha: "MEMBROS"
            Paragraph metaMbrLbl = new Paragraph("PLANO", fHdrReportLbl);
            metaMbrLbl.setAlignment(Element.ALIGN_RIGHT);
            PdfPCell mLbl2 = new PdfPCell(metaMbrLbl);
            mLbl2.setBackgroundColor(HEADER_BG); mLbl2.setBorder(Rectangle.NO_BORDER);
            mLbl2.setPaddingRight(16); mLbl2.setPaddingTop(6); mLbl2.setPaddingBottom(1);
            mLbl2.setHorizontalAlignment(Element.ALIGN_RIGHT);
            metaInner.addCell(mLbl2);

            String plano = "PRO";
            if(subscription.get().getStatus().equals(SubscriptionEntity.Status.TRIAL)) {
                plano = SubscriptionEntity.Status.TRIAL.toString();
            }

            Paragraph metaMbrVal = new Paragraph(String.valueOf(plano), fHdrReportVal);
            metaMbrVal.setAlignment(Element.ALIGN_RIGHT);
            PdfPCell mVal2 = new PdfPCell(metaMbrVal);
            mVal2.setBackgroundColor(HEADER_BG); mVal2.setBorder(Rectangle.NO_BORDER);
            mVal2.setPaddingRight(16); mVal2.setPaddingTop(0); mVal2.setPaddingBottom(10);
            mVal2.setHorizontalAlignment(Element.ALIGN_RIGHT);
            metaInner.addCell(mVal2);

            PdfPCell rightCell = new PdfPCell(metaInner);
            rightCell.setBackgroundColor(HEADER_BG);
            rightCell.setBorder(Rectangle.LEFT);
            rightCell.setBorderColorLeft(DIVIDER_COLOR);
            rightCell.setBorderWidthLeft(0.5f);
            rightCell.setPadding(0);
            headerTable.addCell(rightCell);

            // Linha colorida embaixo do header (accent bar)
            PdfPTable accentBar = new PdfPTable(new float[]{0.25f, 0.25f, 0.25f, 0.25f});
            accentBar.setWidthPercentage(100);
            for (Color c : SEC_ACCENTS) {
                PdfPCell ac = new PdfPCell(new Phrase(""));
                ac.setBackgroundColor(c);
                ac.setBorder(Rectangle.NO_BORDER);
                ac.setFixedHeight(3f);
                accentBar.addCell(ac);
            }

            document.add(headerTable);
            document.add(accentBar);
            document.add(new Paragraph(" "));

            // ════════════════════════════════════════════════════════
            // KPIs
            // ════════════════════════════════════════════════════════
            String[] days = {"90", "30", "15", "05"};
            String[] subLabels = {"Muito inativos", "Inativos", "Pouco ativos", "Recém inativos"};
            StringBuffer[] bufs = {
                    filterOff.ninetyDayOff(),
                    filterOff.thirtyDayOff(),
                    filterOff.fifteenDayOff(),
                    filterOff.fiveDayOff()
            };

            int[] counts = new int[4];
            for (int k = 0; k < 4; k++) {
                counts[k] = (int) bufs[k].toString().lines()
                        .filter(l -> !l.isBlank()).count();
            }

            int totalMembers = slashCommandEvent.getGuild().getMemberCount();
            int totalOff = counts[0] + counts[1] + counts[2] + counts[3];
            double pctOff = totalMembers > 0 ? Math.round(totalOff * 1000.0 / totalMembers) / 10.0 : 0;
            double pctAtv = totalMembers > 0 ? Math.round((totalMembers - totalOff) * 1000.0 / totalMembers) / 10.0 : 0;

            record KpiData(String num, String label, String sub, Color numColor, Color topColor) {}
            var kpiList = List.of(
                    new KpiData(String.valueOf(totalMembers), "membros", "total no servidor", TEXT_PRI, ACCENT),
                    new KpiData(String.valueOf(totalOff), pctOff + "%", "offline", BADGE_OFF_TEXT, BADGE_OFF_TEXT),
                    new KpiData(String.valueOf(totalMembers - totalOff), pctAtv + "%", "ativos recentemente", BADGE_ON_TEXT, BADGE_ON_TEXT)
            );

            PdfPTable bigRow = new PdfPTable(3);
            bigRow.setWidthPercentage(100);

            for (var k : kpiList) {
                Font fNum = new Font(Font.HELVETICA, 22, Font.BOLD, k.numColor());
                Font fLbl = new Font(Font.HELVETICA, 8, Font.BOLD, k.numColor());
                Font fSub = new Font(Font.HELVETICA, 7, Font.NORMAL, TEXT_SEC);

                PdfPTable inner = new PdfPTable(1);
                inner.setWidthPercentage(100);

                PdfPCell n = new PdfPCell(new Paragraph(k.num(), fNum));
                n.setBackgroundColor(WHITE); n.setBorder(Rectangle.TOP);
                n.setBorderWidthTop(2.5f); n.setBorderColorTop(k.topColor());
                n.setPaddingTop(10); n.setPaddingBottom(2); n.setPaddingLeft(4); n.setPaddingRight(4);
                n.setHorizontalAlignment(Element.ALIGN_CENTER);

                PdfPCell lbl = new PdfPCell(new Paragraph(k.label(), fLbl));
                lbl.setBackgroundColor(WHITE); lbl.setBorder(Rectangle.NO_BORDER);
                lbl.setPaddingBottom(2); lbl.setPaddingLeft(4); lbl.setPaddingRight(4);
                lbl.setHorizontalAlignment(Element.ALIGN_CENTER);

                PdfPCell sub = new PdfPCell(new Paragraph(k.sub(), fSub));
                sub.setBackgroundColor(WHITE); sub.setBorder(Rectangle.BOTTOM);
                sub.setBorderColorBottom(BORDER); sub.setBorderWidthBottom(0.4f);
                sub.setPaddingBottom(10); sub.setPaddingLeft(4); sub.setPaddingRight(4);
                sub.setHorizontalAlignment(Element.ALIGN_CENTER);

                inner.addCell(n); inner.addCell(lbl); inner.addCell(sub);

                PdfPCell wrap = new PdfPCell(inner);
                wrap.setBorderColor(BORDER); wrap.setBorderWidth(0.4f);
                wrap.setPadding(0);
                bigRow.addCell(wrap);
            }
            document.add(bigRow);
            document.add(new Paragraph(" "));

            // Small KPI cards por categoria
            PdfPTable smallRow = new PdfPTable(4);
            smallRow.setWidthPercentage(100);

            for (int k = 0; k < 4; k++) {
                Font fNum = new Font(Font.HELVETICA, 22, Font.BOLD, SEC_ACCENTS[k]);
                Font fLbl = new Font(Font.HELVETICA, 8, Font.BOLD, SEC_ACCENTS[k]);
                Font fSub = new Font(Font.HELVETICA, 7, Font.NORMAL, TEXT_SEC);

                PdfPTable inner = new PdfPTable(1);
                inner.setWidthPercentage(100);

                PdfPCell n = new PdfPCell(new Paragraph(String.valueOf(counts[k]), fNum));
                n.setBackgroundColor(WHITE); n.setBorder(Rectangle.TOP);
                n.setBorderWidthTop(2.5f); n.setBorderColorTop(SEC_ACCENTS[k]);
                n.setPaddingTop(10); n.setPaddingBottom(2);
                n.setHorizontalAlignment(Element.ALIGN_CENTER);

                PdfPCell lbl = new PdfPCell(new Paragraph("+" + days[k] + " dias", fLbl));
                lbl.setBackgroundColor(WHITE); lbl.setBorder(Rectangle.NO_BORDER);
                lbl.setPaddingBottom(2); lbl.setHorizontalAlignment(Element.ALIGN_CENTER);

                PdfPCell sub = new PdfPCell(new Paragraph(subLabels[k], fSub));
                sub.setBackgroundColor(WHITE); sub.setBorder(Rectangle.BOTTOM);
                sub.setBorderColorBottom(BORDER); sub.setBorderWidthBottom(0.4f);
                sub.setPaddingBottom(10); sub.setHorizontalAlignment(Element.ALIGN_CENTER);

                inner.addCell(n); inner.addCell(lbl); inner.addCell(sub);

                PdfPCell wrap = new PdfPCell(inner);
                wrap.setBorderColor(BORDER); wrap.setBorderWidth(0.4f);
                wrap.setPadding(0);
                smallRow.addCell(wrap);
            }
            document.add(smallRow);
            document.add(new Paragraph(" "));

            // Divisor
            PdfPTable hr = new PdfPTable(1);
            hr.setWidthPercentage(100);
            PdfPCell hrCell = new PdfPCell(new Phrase(""));
            hrCell.setBackgroundColor(BG);
            hrCell.setBorder(Rectangle.BOTTOM);
            hrCell.setBorderColorBottom(BORDER);
            hrCell.setBorderWidthBottom(0.4f);
            hrCell.setPaddingBottom(4);
            hr.addCell(hrCell);
            document.add(hr);
            document.add(new Paragraph(" "));

            // ════════════════════════════════════════════════════════
            // TABELAS POR SEÇÃO
            // ════════════════════════════════════════════════════════
            float[] colW = { DW * 0.27f, DW * 0.23f, DW * 0.27f, DW * 0.23f };

            for (int s = 0; s < 4; s++) {
                String[] lines = bufs[s].toString().lines()
                        .filter(l -> !l.isBlank()).toArray(String[]::new);

                Font fSecAcc = new Font(Font.HELVETICA, 9, Font.BOLD, SEC_ACCENTS[s]);

                Phrase secPhrase = new Phrase();
                secPhrase.add(new Chunk("Membros offline  ", fSecTitle));
                secPhrase.add(new Chunk("+" + days[s] + " dias", fSecAcc));

                Paragraph cntPara = new Paragraph(
                        lines.length + " membro" + (lines.length != 1 ? "s" : ""), fSecCnt);
                cntPara.setAlignment(Element.ALIGN_RIGHT);

                PdfPTable secBar = new PdfPTable(new float[]{0.7f, 0.3f});
                secBar.setWidthPercentage(100);

                PdfPCell secL = new PdfPCell(new Paragraph(secPhrase));
                secL.setBackgroundColor(WHITE);
                secL.setBorder(Rectangle.LEFT | Rectangle.BOTTOM);
                secL.setBorderWidthLeft(2.5f); secL.setBorderColorLeft(SEC_ACCENTS[s]);
                secL.setBorderWidthBottom(0.4f); secL.setBorderColorBottom(BORDER);
                secL.setPaddingLeft(10); secL.setPaddingTop(8); secL.setPaddingBottom(5);

                PdfPCell secR = new PdfPCell(cntPara);
                secR.setBackgroundColor(WHITE);
                secR.setBorder(Rectangle.BOTTOM);
                secR.setBorderWidthBottom(0.4f); secR.setBorderColorBottom(BORDER);
                secR.setPaddingRight(4); secR.setPaddingTop(8); secR.setPaddingBottom(5);
                secR.setHorizontalAlignment(Element.ALIGN_RIGHT);
                secR.setVerticalAlignment(Element.ALIGN_MIDDLE);

                secBar.addCell(secL);
                secBar.addCell(secR);
                document.add(secBar);

                PdfPTable tbl = new PdfPTable(colW);
                tbl.setWidthPercentage(100);
                tbl.setHeaderRows(1);

                for (String col : new String[]{"Username", "Nome no Servidor", "Último acesso", "Status"}) {
                    PdfPCell h = new PdfPCell(new Phrase(col, fColHead));
                    h.setBackgroundColor(CARD_BG);
                    h.setBorderColor(BORDER); h.setBorderWidth(0.4f);
                    h.setPaddingTop(6); h.setPaddingBottom(6);
                    h.setPaddingLeft(8); h.setPaddingRight(8);
                    h.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    tbl.addCell(h);
                }

                if (lines.length == 0) {
                    PdfPCell empty = new PdfPCell(
                            new Phrase("Nenhum membro encontrado nesta categoria.", fEmpty));
                    empty.setColspan(4); empty.setBackgroundColor(WHITE);
                    empty.setBorderColor(BORDER); empty.setBorderWidth(0.4f);
                    empty.setPadding(10); empty.setHorizontalAlignment(Element.ALIGN_CENTER);
                    tbl.addCell(empty);
                } else {
                    boolean alt = false;
                    for (String line : lines) {
                        String[] cols = line.split("\\s*[|│]\\s*", -1);
                        Color rowBg = alt ? ROW_ALT : WHITE;

                        String username = cols.length > 0 ? cols[0].trim() : "-";
                        String servidor = cols.length > 1 ? cols[1].trim() : "-";
                        String date = cols.length > 2 ? cols[2].trim() : "-";
                        String status = cols.length > 3 ? cols[3].trim() : "-";

                        Font badgeFt = new Font(Font.HELVETICA, 7, Font.BOLD, BADGE_OFF_TEXT);

                        PdfPCell ca = new PdfPCell(new Phrase(username, fCell));
                        ca.setBackgroundColor(rowBg); ca.setBorderColor(BORDER); ca.setBorderWidth(0.4f);
                        ca.setPadding(6); ca.setPaddingLeft(8);

                        PdfPCell cd = new PdfPCell(new Phrase(servidor, fCell));
                        cd.setBackgroundColor(rowBg); cd.setBorderColor(BORDER); cd.setBorderWidth(0.4f);
                        cd.setPadding(6);

                        PdfPCell cdt = new PdfPCell(new Phrase(date, fCellC));
                        cdt.setBackgroundColor(rowBg); cdt.setBorderColor(BORDER); cdt.setBorderWidth(0.4f);
                        cdt.setPadding(6); cdt.setHorizontalAlignment(Element.ALIGN_CENTER);

                        PdfPCell cs = new PdfPCell(new Phrase(status, badgeFt));
                        cs.setBackgroundColor(BADGE_OFF_BG); cs.setBorderColor(BORDER); cs.setBorderWidth(0.4f);
                        cs.setPadding(6); cs.setHorizontalAlignment(Element.ALIGN_CENTER);
                        cs.setVerticalAlignment(Element.ALIGN_MIDDLE);

                        tbl.addCell(ca); tbl.addCell(cd); tbl.addCell(cdt); tbl.addCell(cs);
                        alt = !alt;
                    }
                }
                document.add(tbl);
                document.add(new Paragraph(" "));
            }

            // ════════════════════════════════════════════════════════
            // STATUS BAR FINAL
            // ════════════════════════════════════════════════════════
            StatusBarComponent statusBarComponent = new StatusBarComponent();
            document.add(statusBarComponent.statusBar(TEXT_SEC, WHITE, BORDER, ACCENT));

            document.close();

            slashCommandEvent.getHook()
                    .sendFiles(FileUpload.fromData(outputFile, "members_inactive.pdf"))
                    .queue(success -> outputFile.delete());

        } catch (Exception e) {
            slashCommandEvent.getHook().sendMessage("❌ An error occurred while generating the report.").queue();
            throw new RuntimeException(e);
        } finally {
            if (outputFile != null && outputFile.exists()) outputFile.delete();
        }

    }
}
