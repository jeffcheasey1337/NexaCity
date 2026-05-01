package com.nexacity.server.controller;

import com.nexacity.server.export.*;
import com.nexacity.server.repository.OrderRepository;
import com.nexacity.server.security.UserPrincipal;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "Экспорт", description = "Экспорт данных в Excel и PDF")
@RestController
@RequestMapping("/api/v1/export")
@RequiredArgsConstructor
public class ExportController {

    private final OrderRepository  orderRepo;
    private final ExcelExportService excelService;
    private final PdfExportService   pdfService;

    // ── Заказы пользователя → Excel ──────────────────────
    @Operation(summary = "Экспортировать историю заказов в Excel")
    @GetMapping(value = "/orders/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportOrdersExcel(
            @RequestParam(defaultValue = "90") int days,
            Authentication auth) throws Exception {

        long userId = Long.parseLong(auth.getName());
        LocalDateTime from = LocalDateTime.now().minusDays(days);
        var orders = orderRepo.findByUserIdAfter(userId, from);

        byte[] bytes = excelService.exportOrders(orders);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"orders_" + System.currentTimeMillis() + ".xlsx\"")
            .contentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(bytes);
    }

    // ── Аналитика продавца → PDF ─────────────────────────
    @Operation(summary = "Экспортировать аналитику в PDF")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    @GetMapping(value = "/analytics/pdf", produces = "application/pdf")
    public ResponseEntity<byte[]> exportAnalyticsPdf(
            @RequestParam(defaultValue = "30") int days,
            Authentication auth) throws Exception {

        long sellerId = Long.parseLong(auth.getName());
        LocalDateTime from = LocalDateTime.now().minusDays(days);

        var stats  = orderRepo.getSellerStats(sellerId, from);
        byte[] pdf = pdfService.exportSellerAnalytics(stats, days);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"analytics_" + System.currentTimeMillis() + ".pdf\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }

    // ── Заказы → CSV (лёгкий вариант) ────────────────────
    @Operation(summary = "Экспортировать заказы в CSV")
    @GetMapping(value = "/orders/csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> exportOrdersCsv(
            @RequestParam(defaultValue = "90") int days,
            Authentication auth) throws Exception {

        long userId = Long.parseLong(auth.getName());
        LocalDateTime from = LocalDateTime.now().minusDays(days);
        var orders = orderRepo.findByUserIdAfter(userId, from);
        byte[] csv = excelService.exportOrdersCsv(orders);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"orders.csv\"")
            .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
            .body(csv);
    }
}

// ════════════════════════════════════════════════════════
// ExcelExportService.java — Apache POI
// ════════════════════════════════════════════════════════
package com.nexacity.server.export;

import com.nexacity.server.entity.Order;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelExportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public byte[] exportOrders(List<Order> orders) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Заказы");

            // Стили
            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle dateStyle = wb.createCellStyle();
            CreationHelper helper = wb.getCreationHelper();
            dateStyle.setDataFormat(helper.createDataFormat().getFormat("dd.mm.yyyy hh:mm"));

            CellStyle moneyStyle = wb.createCellStyle();
            moneyStyle.setDataFormat(helper.createDataFormat().getFormat("#,##0.00 ₽"));

            // Заголовок
            Row titleRow = sheet.createRow(0);
            Cell title = titleRow.createCell(0);
            title.setCellValue("История заказов NexaCity");
            Font titleFont = wb.createFont();
            titleFont.setBold(true); titleFont.setFontHeightInPoints((short)14);
            CellStyle titleStyle = wb.createCellStyle(); titleStyle.setFont(titleFont);
            title.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            // Шапка таблицы
            String[] headers = {"№ Заказа", "Тип", "Статус", "Сумма", "Оплата", "Дата создания", "Доставлен"};
            Row headerRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 5000);
            }

            // Данные
            int rowNum = 3;
            for (Order order : orders) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(order.getOrderNumber());
                row.createCell(1).setCellValue(translateType(order.getType().name()));
                row.createCell(2).setCellValue(translateStatus(order.getStatus().name()));

                Cell amountCell = row.createCell(3);
                amountCell.setCellValue(order.getTotalAmount().doubleValue());
                amountCell.setCellStyle(moneyStyle);

                row.createCell(4).setCellValue(
                    order.getPaymentMethod() != null ? order.getPaymentMethod().name() : "—");

                if (order.getCreatedAt() != null)
                    row.createCell(5).setCellValue(order.getCreatedAt().format(FMT));
                if (order.getUpdatedAt() != null
                 && "DONE".equals(order.getStatus().name()))
                    row.createCell(6).setCellValue(order.getUpdatedAt().format(FMT));
            }

            // Итого
            Row totalRow = sheet.createRow(rowNum + 1);
            totalRow.createCell(2).setCellValue("ИТОГО:");
            Cell sumCell = totalRow.createCell(3);
            sumCell.setCellFormula("SUM(D4:D" + rowNum + ")");
            sumCell.setCellStyle(moneyStyle);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportOrdersCsv(List<Order> orders) {
        StringBuilder sb = new StringBuilder();
        sb.append("№ Заказа;Тип;Статус;Сумма;Дата\n");
        for (Order o : orders) {
            sb.append(o.getOrderNumber()).append(';')
              .append(translateType(o.getType().name())).append(';')
              .append(translateStatus(o.getStatus().name())).append(';')
              .append(o.getTotalAmount()).append(';')
              .append(o.getCreatedAt() != null ? o.getCreatedAt().format(FMT) : "—")
              .append('\n');
        }
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private String translateType(String t) {
        return switch (t) {
            case "MARKET" -> "Маркет"; case "FOOD" -> "Еда";
            case "TAXI"   -> "Такси";  case "EVENT" -> "Билет";
            default -> t;
        };
    }
    private String translateStatus(String s) {
        return switch (s) {
            case "PENDING"    -> "Ожидает";    case "CONFIRMED"  -> "Подтверждён";
            case "PREPARING"  -> "Готовится";  case "DELIVERING" -> "В пути";
            case "DONE"       -> "Доставлен";  case "CANCELLED"  -> "Отменён";
            default -> s;
        };
    }
}

// ════════════════════════════════════════════════════════
// PdfExportService.java — iText PDF
// ════════════════════════════════════════════════════════
package com.nexacity.server.export;

import com.itextpdf.kernel.colors.*;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.*;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.*;
import org.springframework.stereotype.Service;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class PdfExportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DeviceRgb BRAND_BLUE  = new DeviceRgb(0, 122, 255);
    private static final DeviceRgb LIGHT_GRAY  = new DeviceRgb(242, 242, 247);

    public byte[] exportSellerAnalytics(Map<String, Object> stats, int days) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (PdfWriter writer  = new PdfWriter(out);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document doc = new Document(pdfDoc)) {

            // Заголовок
            doc.add(new Paragraph("NexaCity — Аналитика продавца")
                .setFontSize(20).setBold().setFontColor(BRAND_BLUE));
            doc.add(new Paragraph("Период: последние " + days + " дней · "
                + "Сформирован: " + LocalDateTime.now().format(FMT))
                .setFontSize(10).setFontColor(ColorConstants.GRAY));
            doc.add(new Paragraph(" "));

            // Карточки метрик
            Table metricsTable = new Table(UnitValue.createPercentArray(new float[]{1,1,1,1}))
                .useAllAvailableWidth();

            addMetricCard(metricsTable, "Выручка",
                formatMoney(stats.getOrDefault("revenue", 0)), BRAND_BLUE);
            addMetricCard(metricsTable, "Заказов",
                String.valueOf(stats.getOrDefault("orderCount", 0)),
                new DeviceRgb(48, 209, 88));
            addMetricCard(metricsTable, "Средний чек",
                formatMoney(stats.getOrDefault("avgOrderAmount", 0)),
                new DeviceRgb(255, 149, 0));
            addMetricCard(metricsTable, "Конверсия",
                stats.getOrDefault("conversionRatePct", "—") + "%",
                new DeviceRgb(94, 92, 230));

            doc.add(metricsTable);
            doc.add(new Paragraph(" "));

            // Топ товары
            doc.add(new Paragraph("Топ продаваемые товары")
                .setFontSize(14).setBold());

            Table topTable = new Table(UnitValue.createPercentArray(new float[]{3,1,1}))
                .useAllAvailableWidth();

            // Шапка
            for (String header : new String[]{"Товар", "Продано", "Выручка"}) {
                topTable.addHeaderCell(new Cell()
                    .add(new Paragraph(header).setBold().setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(BRAND_BLUE));
            }

            @SuppressWarnings("unchecked")
            var topProducts = (java.util.List<Map<String, Object>>)
                stats.getOrDefault("topProducts", java.util.List.of());

            for (int i = 0; i < topProducts.size(); i++) {
                var p = topProducts.get(i);
                com.itextpdf.kernel.colors.Color rowBg = i % 2 == 0
                    ? LIGHT_GRAY : ColorConstants.WHITE;
                topTable.addCell(new Cell()
                    .add(new Paragraph(String.valueOf(p.getOrDefault("title", ""))))
                    .setBackgroundColor(rowBg));
                topTable.addCell(new Cell()
                    .add(new Paragraph(String.valueOf(p.getOrDefault("soldCount", 0))))
                    .setBackgroundColor(rowBg).setTextAlignment(TextAlignment.CENTER));
                topTable.addCell(new Cell()
                    .add(new Paragraph(formatMoney(p.getOrDefault("revenue", 0))))
                    .setBackgroundColor(rowBg).setTextAlignment(TextAlignment.RIGHT));
            }

            doc.add(topTable);

            // Подвал
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("© NexaCity · " + LocalDateTime.now().format(FMT))
                .setFontSize(8).setFontColor(ColorConstants.LIGHT_GRAY));
        }

        return out.toByteArray();
    }

    private void addMetricCard(Table table, String label, String value,
                                 DeviceRgb color) {
        Cell cell = new Cell()
            .add(new Paragraph(label).setFontSize(9).setFontColor(ColorConstants.GRAY))
            .add(new Paragraph(value).setFontSize(18).setBold().setFontColor(color))
            .setBackgroundColor(LIGHT_GRAY)
            .setMargin(4).setPadding(8);
        table.addCell(cell);
    }

    private String formatMoney(Object val) {
        try {
            double d = Double.parseDouble(String.valueOf(val));
            return String.format("%,.0f ₽", d);
        } catch (Exception e) { return "—"; }
    }
}
