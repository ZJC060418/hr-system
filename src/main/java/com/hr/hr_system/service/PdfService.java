package com.hr.hr_system.service;

import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Service
public class PdfService {

    private static PdfFont loadFont() {
        try {
            return PdfFontFactory.createFont("c:/windows/fonts/simsun.ttc,0", PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
        } catch (Exception e) {
            try {
                return PdfFontFactory.createFont("c:/windows/fonts/simhei.ttf", PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
            } catch (Exception e2) {
                try {
                    return PdfFontFactory.createFont("c:/windows/fonts/msyh.ttc,0", PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
                } catch (Exception e3) {
                    throw new RuntimeException("无法加载中文字体", e3);
                }
            }
        }
    }

    /** 生成工资PDF */
    public byte[] generateSalaryPdf(String title, String[] headers, List<Map<String, Object>> data) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);
            PdfFont font = loadFont();
            doc.setFont(font);

            // 标题
            doc.add(new Paragraph(title).setFont(font).setFontSize(14).setBold()
                    .setTextAlignment(TextAlignment.CENTER).setMarginBottom(10));

            // 创建表格，根据列数动态设置列宽
            int colCount = headers.length;
            float[] colWidths;
            if (colCount <= 7) {
                colWidths = new float[colCount];
                java.util.Arrays.fill(colWidths, 1f);
            } else {
                // 超过7列用横向页面并紧凑排列
                pdf.setDefaultPageSize(com.itextpdf.kernel.geom.PageSize.A4.rotate());
                colWidths = new float[colCount];
                for (int i = 0; i < colCount; i++) {
                    colWidths[i] = headers[i].length() > 3 ? 1.5f : 1f;
                }
            }
            Table table = new Table(UnitValue.createPointArray(colWidths)).useAllAvailableWidth();

            // 表头
            for (String h : headers) {
                Cell cell = new Cell().add(new Paragraph(h).setFont(font).setFontSize(9).setBold());
                cell.setTextAlignment(TextAlignment.CENTER);
                cell.setPadding(4);
                table.addHeaderCell(cell);
            }

            // 数据行
            for (Map<String, Object> row : data) {
                for (String key : row.keySet()) {
                    Object val = row.get(key);
                    String text = val != null ? val.toString() : "";
                    Cell cell = new Cell().add(new Paragraph(text).setFont(font).setFontSize(8));
                    cell.setTextAlignment(TextAlignment.CENTER);
                    cell.setPadding(3);
                    table.addCell(cell);
                }
            }
            doc.add(table);
            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("PDF生成失败", e);
        }
    }

    /** 生成考勤PDF */
    public byte[] generateAttendancePdf(String title, String[] headers, List<Map<String, Object>> data) {
        return generateSalaryPdf(title, headers, data);
    }
}
