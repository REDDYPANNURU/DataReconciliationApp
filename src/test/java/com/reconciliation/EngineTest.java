package com.reconciliation;
import com.reconciliation.util.Engine;
import com.reconciliation.util.Engine.Row;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
class EngineTest {
    private static Row row(String id, String amount) { return new Row(id, "2026-12-01", amount, 2); }
    private static List<String> run(List<Row> a, List<Row> b) {
        return Engine.reconcile(a, b).stream().map(Engine.Outcome::status).toList();
    }
    @Test void matchesIgnoringCaseAndSpaces() {
        assertEquals(List.of("MATCHED"), run(List.of(row(" t1 ", "5,000")), List.of(row("T1", "5000.00"))));
    }
    @Test void flagsAmountAndMissing() {
        assertEquals(List.of("AMOUNT_MISMATCH", "MISSING_IN_FILE_B"),
            run(List.of(row("T1", "1"), row("T2", "1")), List.of(row("T1", "2"))));
    }
    @Test void keepsDuplicatesAndInvalidRows() {
        assertEquals(List.of("DUPLICATE", "DUPLICATE"), run(List.of(row("T1", "1"), row("T1", "1")), List.of()));
        assertEquals(List.of("INVALID"), run(List.of(row("T2", "abc")), List.of()));
    }
}
