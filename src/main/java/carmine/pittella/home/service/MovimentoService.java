package carmine.pittella.home.service;

import carmine.pittella.home.model.dto.MovimentoDto;
import carmine.pittella.home.model.dto.request.MovimentiFilterRequestDto;
import carmine.pittella.home.model.dto.response.ImportResultDto;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.List;

public interface MovimentoService {

    /** Movimenti dell'utente che rispettano i filtri (tutti se il filtro è vuoto), dal più recente. */
    List<MovimentoDto> cerca (Long idUtente, MovimentiFilterRequestDto filtro);

    /** Importa i movimenti dal file Excel; i movimenti già presenti vengono ignorati. */
    ImportResultDto importaExcel (Long idUtente, FileUpload file);
}
