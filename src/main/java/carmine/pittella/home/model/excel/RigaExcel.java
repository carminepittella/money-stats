package carmine.pittella.home.model.excel;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Riga valida letta dal file Excel dei movimenti.
 * conto, data, importo e titolo sono sempre valorizzati; gli altri campi possono essere null.
 */
public record RigaExcel(
        String conto,
        LocalDate data,
        BigDecimal importo,
        String titolo,
        String categoria,
        String hashtag,
        String commento) {
}
