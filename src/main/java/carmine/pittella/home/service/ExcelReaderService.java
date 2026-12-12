package carmine.pittella.home.service;

import carmine.pittella.home.model.excel.EsitoLetturaExcel;

import java.nio.file.Path;

public interface ExcelReaderService {

    /** Legge tutti i fogli del file .xlsx dei movimenti, saltando la riga di intestazione di ogni foglio. */
    EsitoLetturaExcel leggiMovimenti (Path file);
}
