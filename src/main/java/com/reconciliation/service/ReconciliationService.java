package com.reconciliation.service;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import com.reconciliation.entity.*;
import com.reconciliation.repository.*;
import com.reconciliation.util.Engine;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
@Service
public class ReconciliationService {
    private final JobRepository jobs;
    private final ResultRepository results;
    public ReconciliationService(JobRepository jobs, ResultRepository results) {
        this.jobs = jobs;
        this.results = results;
    }

    @org.springframework.beans.factory.annotation.Autowired private UserRepository users;
    @org.springframework.beans.factory.annotation.Autowired private AuthService auth;

    @Transactional
    public Job run(MultipartFile a, MultipartFile b, String username) throws IOException {
        List<Engine.Outcome> outcomes = Engine.reconcile(read(a), read(b));
        Job job = new Job();
        job.fileA = cut(a.getOriginalFilename(), 255);
        job.fileB = cut(b.getOriginalFilename(), 255);
        job.user = users.findByUsername(username).orElseThrow();
        jobs.save(job);
        auth.log(username, "UPLOAD");
        results.saveAll(outcomes.stream().map(o -> {
            Result r = new Result();
            r.job = job;
            r.ref = cut(o.ref(), 255);
            r.amountA = o.amountA();
            r.amountB = o.amountB();
            r.dateA = o.dateA();
            r.dateB = o.dateB();
            r.difference = o.difference();
            r.status = o.status();
            r.note = cut(o.note(), 500);
            return r;
        }).toList());
        return job;
    }

    private static String cut(String s, int max) {
        return s == null || s.length() <= max ? s : s.substring(0, max);
    }

    private List<Engine.Row> read(MultipartFile file) throws IOException {
        String name = Objects.toString(file.getOriginalFilename(), "");
        String lower = name.toLowerCase(Locale.ROOT);
        List<String[]> table = new ArrayList<>();
        if (lower.endsWith(".csv")) {
            try (CSVReader csv = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                String[] v;
                while ((v = csv.readNext()) != null) table.add(v);
            } catch (CsvValidationException e) {
                throw new IllegalArgumentException(name + " is not a valid CSV file.");
            }
        } else if (lower.endsWith(".xlsx")) {
            readExcel(file, table);
        } else {
            throw new IllegalArgumentException("Upload CSV or XLSX files only.");
        }
        if (table.isEmpty()) throw new IllegalArgumentException(name + " is empty.");
        List<String> cols = Arrays.stream(table.get(0)).map(h -> h.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "")).toList();
        int id = cols.indexOf("transactionid"), date = cols.indexOf("date"), amount = cols.indexOf("amount");
        if (id < 0 || date < 0 || amount < 0)
            throw new IllegalArgumentException(name + " needs Transaction ID, Date and Amount columns.");
        List<Engine.Row> rows = new ArrayList<>();
        for (int i = 1; i < table.size(); i++) {
            String[] v = table.get(i);
            if (Arrays.stream(v).allMatch(String::isBlank)) continue;
            rows.add(new Engine.Row(cell(v, id), cell(v, date), cell(v, amount), i + 1));
        }
        return rows;
    }

    private static void readExcel(MultipartFile file, List<String[]> table) throws IOException {
        try (var book = new org.apache.poi.xssf.usermodel.XSSFWorkbook(file.getInputStream())) {
            var sheet = book.getSheetAt(0);
            var format = new org.apache.poi.ss.usermodel.DataFormatter();
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                var row = sheet.getRow(i);
                String[] v = new String[row == null ? 0 : Math.max(row.getLastCellNum(), 0)];
                for (int c = 0; c < v.length; c++) {
                    var cell = row.getCell(c);
                    if (cell != null && cell.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC) {
                        v[c] = org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)
                            ? cell.getLocalDateTimeCellValue().toLocalDate().toString()
                            : java.math.BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
                    } else v[c] = format.formatCellValue(cell);
                }
                table.add(v);
            }
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Could not read the Excel file.");
        }
    }

    private static String cell(String[] v, int i) { return i < v.length ? v[i] : ""; }
}
