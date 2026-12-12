package carmine.pittella.home.model.dto.response;

/**
 * Esito dell'import di un file Excel.
 *
 * @param file       nome del file caricato
 * @param righeLette righe con dati trovate nel file (intestazioni e righe vuote escluse)
 * @param importati  movimenti salvati
 * @param duplicati  movimenti ignorati perché già presenti (nel DB o più volte nel file)
 * @param scartati   righe ignorate perché incomplete (mancano conto, data, importo o titolo)
 */
public record ImportResultDto(String file, int righeLette, int importati, int duplicati, int scartati) {
}
