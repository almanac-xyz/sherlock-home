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
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MemberJoinedGuildPdf extends SlashCommand {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    private static final long MAX_RANGE_DAYS = 366;

    private final PlayerRepository playerRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final RoleRepository roleRepository;
    private final ServerRepository serverRepository;

    public MemberJoinedGuildPdf(PlayerRepository playerRepository, SubscriptionRepository subscriptionRepository, RoleRepository roleRepository, ServerRepository serverRepository) {
        this.name = "pdf-members-joined";
        this.help = "Generates a PDF report of members who joined the server within a date range.";
        this.playerRepository = playerRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.options.add(new OptionData(OptionType.STRING, "start-date", "Start date (dd/MM/yyyy)", true));
        this.options.add(new OptionData(OptionType.STRING, "end-date", "End date (dd/MM/yyyy)", true));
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
            String rawStart = slashCommandEvent.getOption("start-date").getAsString();
            String rawEnd = slashCommandEvent.getOption("end-date").getAsString();

            LocalDate startDate;
            LocalDate endDate;
            try {

                Format fmt = new Format();

                startDate = fmt.formatDate(rawStart);
                endDate = fmt.formatDate(rawEnd);
            } catch (DateTimeParseException e) {
                slashCommandEvent.getHook()
                        .sendMessage("❌ Invalid date format. Use **dd/MM/yyyy** (ex: 01/07/2026).")
                        .queue();
                return;
            }

            if (endDate.isBefore(startDate)) {
                slashCommandEvent.getHook()
                        .sendMessage("❌ The end date cannot be earlier than the start date.")
                        .queue();
                return;
            }

            LocalDate today = LocalDate.now(SAO_PAULO);
            if (startDate.isAfter(today) || endDate.isAfter(today)) {
                slashCommandEvent.getHook()
                        .sendMessage("❌ Dates cannot be in the future.")
                        .queue();
                return;
            }

            long rangeInDays = ChronoUnit.DAYS.between(startDate, endDate);
            if (rangeInDays > MAX_RANGE_DAYS) {
                slashCommandEvent.getHook()
                        .sendMessage("❌ The maximum allowed range is " + MAX_RANGE_DAYS + " days.")
                        .queue();
                return;
            }

            // timezone (00:00:00) - (23:59:59.999)
            Date rangeStart = Date.from(startDate.atStartOfDay(SAO_PAULO).toInstant());
            Date rangeEnd = Date.from(endDate.plusDays(1).atStartOfDay(SAO_PAULO).minusNanos(1).toInstant());

            List<PlayerEntity> players = playerRepository.findMembersJoinedGuildBetween(rangeStart, rangeEnd).orElse(List.of());
            Optional<SubscriptionEntity> subscription = subscriptionRepository.findSubscriptionEntitiesByGuildId(guildId);

            String plano = "PRO";
            if(subscription.get().getStatus().equals(SubscriptionEntity.Status.TRIAL)) {
                plano = SubscriptionEntity.Status.TRIAL.toString();
            }

            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter headerFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm");

            String tempDir = System.getProperty("java.io.tmpdir");
            File outputFile = new File(tempDir, guildId + "_" + System.currentTimeMillis() + "_joined.pdf");

            Document document = new Document(PageSize.A4, 45, 45, 22, 40);
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(outputFile));
            writer.setPageEvent(new PdfPageBackground(Theme.BG, Theme.WHITE, Theme.BORDER, Theme.TEXT_SEC));

            document.open();

            float pageWidth = document.getPageSize().getWidth()
                    - document.leftMargin() - document.rightMargin();

            document.add(buildHeader(slashCommandEvent, plano, now, headerFmt, startDate, endDate));
            document.add(buildAccentBar());
            document.add(new Paragraph(" "));

            int totalJoined = players.size();
            int totalServidor = slashCommandEvent.getGuild().getMemberCount();
            document.add(buildKpiRow(totalServidor, totalJoined));
            document.add(new Paragraph(" "));
            document.add(buildDivider());
            document.add(new Paragraph(" "));

            document.add(buildSectionBar(totalJoined));
            document.add(buildMembersTable(players, pageWidth));
            document.add(new Paragraph(" "));

            document.add(new StatusBarComponent()
                    .statusBar(Theme.TEXT_SEC, Theme.WHITE, Theme.BORDER, Theme.JOIN_ACCENT));

            document.close();

            File finalOutputFile = outputFile;
            slashCommandEvent.getHook()
                    .sendFiles(FileUpload.fromData(finalOutputFile, "members_joined.pdf"))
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

    private PdfPTable buildHeader(SlashCommandEvent event, String plano, LocalDateTime now, DateTimeFormatter fmt,
                                  LocalDate startDate, LocalDate endDate) throws IOException {
        CaptureIconGuildImg captureIconGuildImg = new CaptureIconGuildImg();
        Image guildIcon = captureIconGuildImg.captureIconGuildImg(event);

        PdfPTable headerTable = new PdfPTable(new float[]{0.12f, 0.55f, 0.33f});
        headerTable.setWidthPercentage(100);

        headerTable.addCell(buildIconCell(guildIcon));
        headerTable.addCell(buildTitleCell(event, guildIcon, startDate, endDate));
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

    private PdfPCell buildTitleCell(SlashCommandEvent event, Image guildIcon, LocalDate startDate, LocalDate endDate) {
        DateTimeFormatter shortFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        Paragraph guildBlock = new Paragraph();
        guildBlock.add(new Chunk(event.getGuild().getName(), Theme.fHdrGuildName));
        guildBlock.add(Chunk.NEWLINE);
        guildBlock.add(new Chunk("  Sherlock-Home  ·  Members Joined Report", Theme.fHdrBotNameGreen));
        guildBlock.add(Chunk.NEWLINE);
        guildBlock.add(new Chunk(
                "  Período: " + startDate.format(shortFmt) + " a " + endDate.format(shortFmt),
                Theme.fHdrBotNameLightBlue));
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
                new Color(22, 163, 74),
                new Color(21, 128, 61),
                new Color(34, 197, 94),
                new Color(134, 239, 172),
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

    private PdfPTable buildKpiRow(int totalServidor, int totalJoined) {
        List<KpiData> kpiList = List.of(
                new KpiData(String.valueOf(totalServidor), "membros", "total no servidor",
                        Theme.TEXT_PRI, Theme.JOIN_KPI_TOP),
                new KpiData(String.valueOf(totalJoined), "entraram", "registrados no período",
                        Theme.JOIN_BADGE_TEXT, Theme.JOIN_ACCENT)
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

    private PdfPTable buildSectionBar(int totalJoined) {
        Phrase secPhrase = new Phrase(new Chunk("Membros que entraram no servidor", Theme.fSecTitle));

        Paragraph cntPara = new Paragraph(
                totalJoined + " membro" + (totalJoined != 1 ? "s" : ""), Theme.fSecCnt);
        cntPara.setAlignment(Element.ALIGN_RIGHT);

        PdfPTable secBar = new PdfPTable(new float[]{0.7f, 0.3f});
        secBar.setWidthPercentage(100);

        PdfPCell secL = new PdfPCell(new Paragraph(secPhrase));
        secL.setBackgroundColor(Theme.WHITE);
        secL.setBorder(Rectangle.LEFT | Rectangle.BOTTOM);
        secL.setBorderWidthLeft(2.5f);
        secL.setBorderColorLeft(Theme.JOIN_ACCENT);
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
        float[] colW = {pageWidth * 0.34f, pageWidth * 0.33f, pageWidth * 0.33f};
        PdfPTable tbl = new PdfPTable(colW);
        tbl.setWidthPercentage(100);
        tbl.setHeaderRows(1);

        for (String col : new String[]{"Username", "Nome no Servidor", "Entrou em"}) {
            tbl.addCell(buildHeaderCell(col));
        }

        if (players.isEmpty()) {
            PdfPCell empty = new PdfPCell(new Phrase("Nenhum membro registrado como entrada no período.", Theme.fEmpty));
            empty.setColspan(3);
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

        String username = player.getUsername() != null ? player.getUsername() : "-";
        String guildName = player.getGuildname() != null ? player.getGuildname() : "-";
        String joinedAt = player.getJoinedserver() != null
                ? player.getJoinedserver().toInstant()
                  .atZone(SAO_PAULO)
                  .toLocalDateTime()
                  .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "-";

        PdfPCell ca = bodyCell(username, Theme.fCell, rowBg, 8);
        PdfPCell cd = bodyCell(guildName, Theme.fCell, rowBg, 6);

        PdfPCell cj = bodyCell(joinedAt, Theme.fCellC, rowBg, 6);
        cj.setHorizontalAlignment(Element.ALIGN_CENTER);

        tbl.addCell(ca); tbl.addCell(cd); tbl.addCell(cj);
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