package com.reconciliation.service;
import com.lowagie.text.*;
import java.util.List;
import com.lowagie.text.pdf.*;
import com.reconciliation.entity.*;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
@Service
public class ReportService {
    private static final String[] HEAD = {"Reference", "Amount A", "Amount B", "Difference", "Date A", "Date B", "Status", "Note"};

    private static List<String> cells(Result r) {
        return java.util.stream.Stream.of(r.ref, r.amountA, r.amountB, r.difference, r.dateA, r.dateB, r.status, r.note)
            .map(v -> Objects.toString(v, "")).toList();
    }

    private static List<String> summary(Job job, List<Result> results) {
        List<String> lines = new ArrayList<>(List.of("Job ID: " + job.id, "Date: " + job.createdAt,
            "Files: " + job.fileA + " / " + job.fileB, "Total result rows: " + results.size()));
        results.stream().collect(Collectors.groupingBy(r -> r.status, TreeMap::new, Collectors.counting()))
            .forEach((status, count) -> lines.add(status + ": " + count));
        return lines;
    }

    public byte[] excel(Job job, List<Result> results) throws IOException {
        try (var book = new XSSFWorkbook(); var out = new ByteArrayOutputStream()) {
            var top = book.createSheet("Summary");
            int i = 0;
            for (String line : summary(job, results)) top.createRow(i++).createCell(0).setCellValue(line);
            var sheet = book.createSheet("Transactions");
            var head = sheet.createRow(0);
            for (int c = 0; c < HEAD.length; c++) head.createCell(c).setCellValue(HEAD[c]);
            int n = 1;
            for (Result r : results) {
                var row = sheet.createRow(n++);
                int c = 0;
                for (String v : cells(r)) row.createCell(c++).setCellValue(v);
            }
            book.write(out);
            return out.toByteArray();
        }
    }

    public byte[] pdf(Job job, List<Result> results) {
        var out = new ByteArrayOutputStream();
        var doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("Reconciliation report"));
        summary(job, results).forEach(line -> doc.add(new Paragraph(line)));
        var table = new PdfPTable(HEAD.length);
        table.setWidthPercentage(100);
        table.setSpacingBefore(12);
        table.setHeaderRows(1);
        for (String h : HEAD) table.addCell(h);
        results.forEach(r -> cells(r).forEach(table::addCell));
        doc.add(table);
        doc.close();
        return out.toByteArray();
    }
}
