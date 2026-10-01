package com.bot.commands.reports;

import com.bot.commands.reports.color.Theme;
import com.bot.entity.PlayerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.repository.PlayerRepository;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.tenant.TenantContext;
import com.bot.utils.Components;
import com.bot.utils.Format;
import com.bot.utils.SchemaContext;
import com.bot.utils.components.CaptureIconGuildImg;
import com.bot.utils.components.PdfPageBackground;
import com.bot.utils.components.StatusBarComponent;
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
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class MemberOutGuildPdf extends SlashCommand {

    private final PlayerRepository playerRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final RoleRepository roleRepository;
    private final ServerRepository serverRepository;

    public MemberOutGuildPdf(PlayerRepository playerRepository, SubscriptionRepository subscriptionRepository, RoleRepository roleRepository, ServerRepository serverRepository) {
        this.name = "pdf-members-left";
        this.help = "Generates a PDF report of members who left the server.";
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

        try {
            List<PlayerEntity> players = playerRepository.findMembersOutGuild().orElse(List.of());
            Optional<SubscriptionEntity> subscription = subscriptionRepository.findSubscriptionEntitiesByGuildId(guildId);

            String plano = "PRO";
            if(subscription.get().getStatus().equals(SubscriptionEntity.Status.TRIAL)) {
                plano = SubscriptionEntity.Status.TRIAL.toString();
            }

            LocalDateTime now = LocalDateTime.now();

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm");

            String tempDir = System.getProperty("java.io.tmpdir");
            File outputFile = new File(tempDir, guildId + "_" + System.currentTimeMillis() + "_left.pdf");

            Document document = new Document(PageSize.A4, 45, 45, 22, 40);
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(outputFile));
            writer.setPageEvent(new PdfPageBackground(Theme.BG, Theme.WHITE, Theme.BORDER, Theme.TEXT_SEC));

            document.open();

            float pageWidth = document.getPageSize().getWidth()
                    - document.leftMargin() - document.rightMargin();

            document.add(buildHeader(slashCommandEvent, plano, now, fmt));
            document.add(buildAccentBar());
            document.add(new Paragraph(" "));

            int totalSairam = players.size();
            int totalServidor = slashCommandEvent.getGuild().getMemberCount();
            document.add(buildKpiRow(totalServidor, totalSairam));
            document.add(new Paragraph(" "));
            document.add(buildDivider());
            document.add(new Paragraph(" "));

            document.add(buildSectionBar(totalSairam));
            document.add(buildMembersTable(players, pageWidth));
            document.add(new Paragraph(" "));

            document.add(new StatusBarComponent()
                    .statusBar(Theme.TEXT_SEC, Theme.WHITE, Theme.BORDER, Theme.ACCENT));

            document.close();

            File finalOutputFile = outputFile;
            slashCommandEvent.getHook()
                    .sendFiles(FileUpload.fromData(finalOutputFile, "members_left.pdf"))
                    .queue(
                            success -> deleteQuietly(finalOutputFile),
                            error -> {
                                deleteQuietly(finalOutputFile);
                            });
        } catch (Exception e) {
            slashCommandEvent.getHook().sendMessage("❌ An error occurred while generating the report.").queue();
            throw new RuntimeException(e);
        } finally {
            TenantContext.clear();
        }
    }

// ════════════════════════════════════════════════════════
// Helpers
// ════════════════════════════════════════════════════════

    private void deleteQuietly(File file) {
        file.delete();
    }

    private PdfPTable buildHeader(SlashCommandEvent event, String plano, LocalDateTime now, DateTimeFormatter fmt) throws IOException {
        CaptureIconGuildImg captureIconGuildImg = new CaptureIconGuildImg();
        Image guildIcon = captureIconGuildImg.captureIconGuildImg(event);

        PdfPTable headerTable = new PdfPTable(new float[]{0.12f, 0.55f, 0.33f});
        headerTable.setWidthPercentage(100);

        headerTable.addCell(buildIconCell(guildIcon));
        headerTable.addCell(buildTitleCell(event, guildIcon));
        headerTable.addCell(buildMetaCell(plano, now, fmt));

        return headerTable;
    }

    private PdfPCell buildIconCell(Image guildIcon) {
        PdfPCell iconCell = new PdfPCell(guildIcon, false);
        iconCell.setBackgroundColor(Theme.HEADER_BG);
        iconCell.setBorder(Rectangle.NO_BORDER);
        iconCell.setPaddingLeft(16);
        iconCell.setPaddingTop(14);
        iconCell.setPaddingBottom(14);
        iconCell.setPaddingRight(0);
        iconCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        iconCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return iconCell;
    }

    private PdfPCell buildTitleCell(SlashCommandEvent event, Image guildIcon) {
        Paragraph guildBlock = new Paragraph();
        guildBlock.add(new Chunk(event.getGuild().getName(), Theme.fHdrGuildName));
        guildBlock.add(Chunk.NEWLINE);
        guildBlock.add(new Chunk("  Sherlock-Home  ·  Members Left Report", Theme.fHdrBotNameRed));
        guildBlock.setLeading(0, 1.4f);

        PdfPCell titleCell = new PdfPCell(guildBlock);
        titleCell.setBackgroundColor(Theme.HEADER_BG);
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setPaddingLeft(guildIcon != null ? 12 : 16);
        titleCell.setPaddingTop(14);
        titleCell.setPaddingBottom(14);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return titleCell;
    }

    private PdfPCell buildMetaCell(String plano, LocalDateTime now, DateTimeFormatter fmt) {
        PdfPTable metaInner = new PdfPTable(1);
        metaInner.setWidthPercentage(100);

        metaInner.addCell(metaLabelCell("GERADO EM", 10, 1));
        metaInner.addCell(metaValueCell(now.format(fmt), Theme.fHdrMetaVal, 0, 6));

        PdfPCell sep = new PdfPCell(new Phrase(""));
        sep.setBackgroundColor(Theme.DIVIDER_COLOR);
        sep.setBorder(Rectangle.NO_BORDER);
        sep.setFixedHeight(1f);
        metaInner.addCell(sep);

        metaInner.addCell(metaLabelCell("PLANO", 6, 1));
        metaInner.addCell(metaValueCell(plano, Theme.fHdrReportVal, 0, 10));

        PdfPCell rightCell = new PdfPCell(metaInner);
        rightCell.setBackgroundColor(Theme.HEADER_BG);
        rightCell.setBorder(Rectangle.LEFT);
        rightCell.setBorderColorLeft(Theme.DIVIDER_COLOR);
        rightCell.setBorderWidthLeft(0.5f);
        rightCell.setPadding(0);
        return rightCell;
    }

    private PdfPCell metaLabelCell(String text, float paddingTop, float paddingBottom) {
        Paragraph p = new Paragraph(text, Theme.fHdrReportLbl);
        p.setAlignment(Element.ALIGN_RIGHT);
        PdfPCell cell = new PdfPCell(p);
        cell.setBackgroundColor(Theme.HEADER_BG);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPaddingRight(16);
        cell.setPaddingTop(paddingTop);
        cell.setPaddingBottom(paddingBottom);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return cell;
    }

    private PdfPCell metaValueCell(String text, Font font, float paddingTop, float paddingBottom) {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(Element.ALIGN_RIGHT);
        PdfPCell cell = new PdfPCell(p);
        cell.setBackgroundColor(Theme.HEADER_BG);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPaddingRight(16);
        cell.setPaddingTop(paddingTop);
        cell.setPaddingBottom(paddingBottom);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return cell;
    }

    private PdfPTable buildAccentBar() {
        PdfPTable accentBar = new PdfPTable(new float[]{0.25f, 0.25f, 0.25f, 0.25f});
        accentBar.setWidthPercentage(100);
        Color[] accentColors = {
                new Color(220, 38, 38),
                new Color(185, 28, 28),
                new Color(239, 68, 68),
                new Color(252, 165, 165),
        };
        for (Color c : accentColors) {
            PdfPCell ac = new PdfPCell(new Phrase(""));
            ac.setBackgroundColor(c);
            ac.setBorder(Rectangle.NO_BORDER);
            ac.setFixedHeight(3f);
            accentBar.addCell(ac);
        }
        return accentBar;
    }

    private record KpiData(String num, String label, String sub, Color numColor, Color topColor) {}

    private PdfPTable buildKpiRow(int totalServidor, int totalSairam) {
        List<KpiData> kpiList = List.of(
                new KpiData(String.valueOf(totalServidor), "membros", "total no servidor",
                        Theme.TEXT_PRI, new Color(79, 70, 229)),
                new KpiData(String.valueOf(totalSairam), "saíram", "registrados no banco",
                        Theme.BADGE_TEXT, Theme.ACCENT)
        );

        PdfPTable bigRow = new PdfPTable(2);
        bigRow.setWidthPercentage(100);
        kpiList.forEach(k -> bigRow.addCell(buildKpiCell(k)));
        return bigRow;
    }

    private PdfPCell buildKpiCell(KpiData k) {
        Font fNum = new Font(Font.HELVETICA, 22, Font.BOLD, k.numColor());
        Font fLbl = new Font(Font.HELVETICA, 8, Font.BOLD, k.numColor());
        Font fSub = new Font(Font.HELVETICA, 7, Font.NORMAL, Theme.TEXT_SEC);

        PdfPTable inner = new PdfPTable(1);
        inner.setWidthPercentage(100);

        PdfPCell n = new PdfPCell(new Paragraph(k.num(), fNum));
        n.setBackgroundColor(Theme.WHITE);
        n.setBorder(Rectangle.TOP);
        n.setBorderWidthTop(2.5f);
        n.setBorderColorTop(k.topColor());
        n.setPaddingTop(10); n.setPaddingBottom(2); n.setPaddingLeft(4); n.setPaddingRight(4);
        n.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPCell lbl = new PdfPCell(new Paragraph(k.label(), fLbl));
        lbl.setBackgroundColor(Theme.WHITE);
        lbl.setBorder(Rectangle.NO_BORDER);
        lbl.setPaddingBottom(2); lbl.setPaddingLeft(4); lbl.setPaddingRight(4);
        lbl.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPCell sub = new PdfPCell(new Paragraph(k.sub(), fSub));
        sub.setBackgroundColor(Theme.WHITE);
        sub.setBorder(Rectangle.BOTTOM);
        sub.setBorderColorBottom(Theme.BORDER);
        sub.setBorderWidthBottom(0.4f);
        sub.setPaddingBottom(10); sub.setPaddingLeft(4); sub.setPaddingRight(4);
        sub.setHorizontalAlignment(Element.ALIGN_CENTER);

        inner.addCell(n); inner.addCell(lbl); inner.addCell(sub);

        PdfPCell wrap = new PdfPCell(inner);
        wrap.setBorderColor(Theme.BORDER);
        wrap.setBorderWidth(0.4f);
        wrap.setPadding(0);
        return wrap;
    }

    private PdfPTable buildDivider() {
        PdfPTable hr = new PdfPTable(1);
        hr.setWidthPercentage(100);
        PdfPCell hrCell = new PdfPCell(new Phrase(""));
        hrCell.setBackgroundColor(Theme.BG);
        hrCell.setBorder(Rectangle.BOTTOM);
        hrCell.setBorderColorBottom(Theme.BORDER);
        hrCell.setBorderWidthBottom(0.4f);
        hrCell.setPaddingBottom(4);
        hr.addCell(hrCell);
        return hr;
    }

    private PdfPTable buildSectionBar(int totalSairam) {
        Phrase secPhrase = new Phrase(new Chunk("Membros que saíram do servidor", Theme.fSecTitle));

        Paragraph cntPara = new Paragraph(
                totalSairam + " membro" + (totalSairam != 1 ? "s" : ""), Theme.fSecCnt);
        cntPara.setAlignment(Element.ALIGN_RIGHT);

        PdfPTable secBar = new PdfPTable(new float[]{0.7f, 0.3f});
        secBar.setWidthPercentage(100);

        PdfPCell secL = new PdfPCell(new Paragraph(secPhrase));
        secL.setBackgroundColor(Theme.WHITE);
        secL.setBorder(Rectangle.LEFT | Rectangle.BOTTOM);
        secL.setBorderWidthLeft(2.5f);
        secL.setBorderColorLeft(Theme.ACCENT);
        secL.setBorderWidthBottom(0.4f);
        secL.setBorderColorBottom(Theme.BORDER);
        secL.setPaddingLeft(10); secL.setPaddingTop(8); secL.setPaddingBottom(5);

        PdfPCell secR = new PdfPCell(cntPara);
        secR.setBackgroundColor(Theme.WHITE);
        secR.setBorder(Rectangle.BOTTOM);
        secR.setBorderWidthBottom(0.4f);
        secR.setBorderColorBottom(Theme.BORDER);
        secR.setPaddingRight(4); secR.setPaddingTop(8); secR.setPaddingBottom(5);
        secR.setHorizontalAlignment(Element.ALIGN_RIGHT);
        secR.setVerticalAlignment(Element.ALIGN_MIDDLE);

        secBar.addCell(secL);
        secBar.addCell(secR);
        return secBar;
    }

    private PdfPTable buildMembersTable(List<PlayerEntity> players, float pageWidth) {
        float[] colW = {pageWidth * 0.25f, pageWidth * 0.25f, pageWidth * 0.25f, pageWidth * 0.25f};
        PdfPTable tbl = new PdfPTable(colW);
        tbl.setWidthPercentage(100);
        tbl.setHeaderRows(1);

        for (String col : new String[]{"Username", "Nome no Servidor", "Entrou em", "Saiu em"}) {
            tbl.addCell(buildHeaderCell(col));
        }

        if (players.isEmpty()) {
            PdfPCell empty = new PdfPCell(new Phrase("Nenhum membro registrado como saído.", Theme.fEmpty));
            empty.setColspan(4);
            empty.setBackgroundColor(Theme.WHITE);
            empty.setBorderColor(Theme.BORDER);
            empty.setBorderWidth(0.4f);
            empty.setPadding(10);
            empty.setHorizontalAlignment(Element.ALIGN_CENTER);
            tbl.addCell(empty);
            return tbl;
        }

        boolean alt = false;
        for (PlayerEntity player : players) {
            addPlayerRow(tbl, player, alt);
            alt = !alt;
        }
        return tbl;
    }

    private PdfPCell buildHeaderCell(String text) {
        PdfPCell h = new PdfPCell(new Phrase(text, Theme.fColHead));
        h.setBackgroundColor(Theme.CARD_BG);
        h.setBorderColor(Theme.BORDER);
        h.setBorderWidth(0.4f);
        h.setPaddingTop(6); h.setPaddingBottom(6); h.setPaddingLeft(8); h.setPaddingRight(8);
        h.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return h;
    }

    private void addPlayerRow(PdfPTable tbl, PlayerEntity player, boolean alt) {
        Color rowBg = alt ? Theme.ROW_ALT : Theme.WHITE;
        Format format = new Format();

        String username = player.getUsername() != null ? player.getUsername() : "-";
        String guildName = player.getGuildname() != null ? player.getGuildname() : "-";
        String joinedAt = player.getLeftserver() != null
                ? player.getLeftserver().toInstant()
                  .atZone(java.time.ZoneId.of("America/Sao_Paulo"))
                  .toLocalDateTime()
                  .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "-";
        String leftAt = player.getLeftserver() != null ? format.formatDateAndHour(player.getLeftserver()) : "-";

        PdfPCell ca = bodyCell(username, Theme.fCell, rowBg, 8);
        PdfPCell cd = bodyCell(guildName, Theme.fCell, rowBg, 6);

        PdfPCell cj = bodyCell(joinedAt, Theme.fCellC, rowBg, 6);
        cj.setHorizontalAlignment(Element.ALIGN_CENTER);

        PdfPCell cl = bodyCell(leftAt, Theme.fBadge, Theme.BADGE_BG, 6);
        cl.setHorizontalAlignment(Element.ALIGN_CENTER);
        cl.setVerticalAlignment(Element.ALIGN_MIDDLE);

        tbl.addCell(ca); tbl.addCell(cd); tbl.addCell(cj); tbl.addCell(cl);
    }

    private PdfPCell bodyCell(String text, Font font, Color bg, float paddingLeft) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setBorderColor(Theme.BORDER);
        cell.setBorderWidth(0.4f);
        cell.setPadding(6);
        if (paddingLeft > 6) cell.setPaddingLeft(paddingLeft);
        return cell;
    }
}
