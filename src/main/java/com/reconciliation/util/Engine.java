package com.reconciliation.util;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.*;
import java.util.*;

/** Matches rows by reference using hash maps, never by row position. */
public final class Engine {
    public record Row(String ref, String date, String amount, int line) {}
    public record Outcome(String ref, BigDecimal amountA, BigDecimal amountB, LocalDate dateA,
                          LocalDate dateB, BigDecimal difference, String status, String note) {}

    public static List<Outcome> reconcile(List<Row> a, List<Row> b) {
        List<Outcome> out = new ArrayList<>();
        Map<String, List<Row>> left = group(a, "A", out), right = group(b, "B", out);
        Set<String> keys = new LinkedHashSet<>(left.keySet());
        keys.addAll(right.keySet());
        for (String key : keys) {
            List<Row> x = left.getOrDefault(key, List.of()), y = right.getOrDefault(key, List.of());
            boolean duplicate = x.size() > 1 || y.size() > 1;
            boolean invalid = x.stream().anyMatch(r -> !valid(r)) || y.stream().anyMatch(r -> !valid(r));
            if (duplicate || invalid) {
                String status = duplicate ? "DUPLICATE" : "INVALID";
                x.forEach(r -> out.add(single(r, "A", status)));
                y.forEach(r -> out.add(single(r, "B", status)));
            } else if (y.isEmpty()) {
                out.add(single(x.get(0), "A", "MISSING_IN_FILE_B"));
            } else if (x.isEmpty()) {
                out.add(single(y.get(0), "B", "MISSING_IN_FILE_A"));
            } else {
                Row l = x.get(0), r = y.get(0);
                BigDecimal m = amount(l.amount()), n = amount(r.amount());
                LocalDate d = date(l.date()), e = date(r.date());
                boolean sameDate = d.equals(e);
                String status = m.compareTo(n) != 0 ? "AMOUNT_MISMATCH" : sameDate ? "MATCHED" : "DATE_MISMATCH";
                out.add(new Outcome(l.ref().strip(), m, n, d, e, m.subtract(n), status,
                        sameDate ? "" : "Dates differ"));
            }
        }
        return out;
    }

    private static Map<String, List<Row>> group(List<Row> rows, String file, List<Outcome> out) {
        Map<String, List<Row>> map = new LinkedHashMap<>();
        for (Row r : rows) {
            if (r.ref().isBlank()) out.add(single(r, file, "MISSING_REFERENCE"));
            else map.computeIfAbsent(r.ref().strip().toUpperCase(Locale.ROOT), k -> new ArrayList<>()).add(r);
        }
        return map;
    }

    private static Outcome single(Row r, String file, String status) {
        boolean a = file.equals("A");
        BigDecimal m = amount(r.amount());
        LocalDate d = date(r.date());
        String note = "File " + file + " line " + r.line() + " (date: " + r.date() + ", amount: " + r.amount() + ")";
        return new Outcome(r.ref().strip(), a ? m : null, a ? null : m, a ? d : null, a ? null : d, null, status, note);
    }

    private static boolean valid(Row r) { return amount(r.amount()) != null && date(r.date()) != null; }

    static BigDecimal amount(String s) {
        try {
            BigDecimal v = new BigDecimal(s.strip().replace(",", ""));
            boolean fits = v.stripTrailingZeros().scale() <= 2 && v.abs().compareTo(new BigDecimal("1E15")) < 0;
            return fits ? v.setScale(2) : null;
        } catch (NumberFormatException e) { return null; }
    }

    static LocalDate date(String s) {
        for (String p : new String[]{"uuuu-MM-dd", "dd-MM-uuuu", "dd/MM/uuuu"}) {
            try {
                return LocalDate.parse(s.strip(), DateTimeFormatter.ofPattern(p).withResolverStyle(ResolverStyle.STRICT));
            } catch (DateTimeParseException ignored) { /* try the next format */ }
        }
        return null;
    }
}
