package carmine.pittella.home.bean;

import carmine.pittella.home.exception.BadRequestException;
import carmine.pittella.home.model.excel.EsitoLetturaExcel;
import carmine.pittella.home.model.excel.RigaExcel;
import carmine.pittella.home.service.ExcelReaderService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Parser del file Excel dei movimenti. Non accede al database.
 * <p>
 * Colonne: A conto, B data, C importo, G titolo, J categoria, K commento, L hashtag.
 */
@Slf4j
@ApplicationScoped
public class ExcelReaderBean implements ExcelReaderService {

    static final int COL_CONTO = 0;
    static final int COL_DATA = 1;
    static final int COL_IMPORTO = 2;
    static final int COL_TITOLO = 6;
    static final int COL_CATEGORIA = 9;
    static final int COL_COMMENTO = 10;
    static final int COL_HASHTAG = 11;

    // lunghezze massime delle colonne sul DB
    private static final int MAX_NOME = 50;
    private static final int MAX_TITOLO = 100;
    private static final int MAX_COMMENTO = 255;

    private static final DateTimeFormatter DATA_ISO = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATA_ITALIANA = DateTimeFormatter.ofPattern("dd-MMM-yy", Locale.ITALIAN);

    @Override
    public EsitoLetturaExcel leggiMovimenti (Path file) {
        List<RigaExcel> righe = new ArrayList<>();
        int scartate = 0;

        try (InputStream is = Files.newInputStream(file);
             Workbook wb = new XSSFWorkbook(is)) {

            for (Sheet sheet : wb) {
                for (Row row : sheet) {
                    if (row.getRowNum() == 0 || isVuota(row)) continue;

                    RigaExcel riga = leggiRiga(row);
                    if (riga != null) {
                        righe.add(riga);
                    } else {
                        scartate++;
                        log.warn("Riga scartata (manca conto, data, importo o titolo): foglio '{}', riga {}", sheet.getSheetName(), row.getRowNum() + 1);
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            // file corrotto o non .xlsx: POI lancia sia IOException sia eccezioni runtime
            log.error("Lettura del file Excel fallita", e);
            throw new BadRequestException("IMPORT_MOVIMENTI", "Il file non è un Excel (.xlsx) valido", e.getMessage());
        }

        log.info("Lettura Excel completata: {} righe valide, {} scartate", righe.size(), scartate);
        return new EsitoLetturaExcel(righe, scartate);
    }


    /*========================== PRIVATE ==========================*/

    /** @return la riga letta, o null se mancano i campi obbligatori */
    private RigaExcel leggiRiga (Row row) {
        String conto = limita(testo(row.getCell(COL_CONTO)), MAX_NOME);
        LocalDate data = data(row.getCell(COL_DATA));
        BigDecimal importo = importo(row.getCell(COL_IMPORTO));
        String titolo = limita(testo(row.getCell(COL_TITOLO)), MAX_TITOLO);

        if (conto == null || data == null || importo == null || titolo == null) {
            return null;
        }
        return new RigaExcel(
                conto,
                data,
                importo,
                titolo,
                limita(testo(row.getCell(COL_CATEGORIA)), MAX_NOME),
                limita(testo(row.getCell(COL_HASHTAG)), MAX_NOME),
                limita(testo(row.getCell(COL_COMMENTO)), MAX_COMMENTO));
    }

    /** Riga senza nessun dato nelle colonne usate (righe vuote o solo formattate). */
    private boolean isVuota (Row row) {
        for (int col : new int[]{COL_CONTO, COL_DATA, COL_IMPORTO, COL_TITOLO}) {
            Cell cell = row.getCell(col);
            if (cell != null && cell.getCellType() != CellType.BLANK && testo(cell) != null) {
                return false;
            }
        }
        return true;
    }

    private String testo (Cell cell) {
        if (cell == null) return null;
        String valore = switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getLocalDateTimeCellValue().toLocalDate().toString()
                    : BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> formula(cell);
            default -> null;
        };
        return valore == null || valore.isBlank() ? null : valore.trim();
    }

    private String formula (Cell cell) {
        return switch (cell.getCachedFormulaResultType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
            default -> null;
        };
    }

    private BigDecimal importo (Cell cell) {
        if (cell == null) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC
                || (cell.getCellType() == CellType.FORMULA && cell.getCachedFormulaResultType() == CellType.NUMERIC)) {
                return BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);
            }
            String testo = testo(cell);
            return testo == null ? null : new BigDecimal(testo.replace(",", ".")).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException | IllegalStateException e) {
            return null;
        }
    }

    private LocalDate data (Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }
        String testo = cell.getCellType() == CellType.STRING ? cell.getStringCellValue().trim() : null;
        if (testo == null || testo.isEmpty()) return null;
        for (DateTimeFormatter formatter : List.of(DATA_ISO, DATA_ITALIANA)) {
            try {
                return LocalDate.parse(testo, formatter);
            } catch (DateTimeParseException ignored) {
                // provo il formato successivo
            }
        }
        return null;
    }

    private static String limita (String valore, int max) {
        return valore == null || valore.length() <= max ? valore : valore.substring(0, max);
    }
}
