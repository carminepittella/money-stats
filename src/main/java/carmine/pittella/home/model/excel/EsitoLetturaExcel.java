package carmine.pittella.home.model.excel;

import java.util.List;

/**
 * Risultato della lettura del file Excel.
 *
 * @param righe    righe complete, pronte per l'import
 * @param scartate righe con dati ma incomplete (manca conto, data, importo o titolo)
 */
public record EsitoLetturaExcel(List<RigaExcel> righe, int scartate) {
}
