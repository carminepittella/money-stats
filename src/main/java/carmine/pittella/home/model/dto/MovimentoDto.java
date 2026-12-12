package carmine.pittella.home.model.dto;

import carmine.pittella.home.model.enums.TipologiaEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimentoDto {

    private Long id;
    private LocalDate data;
    private TipologiaEnum tipologia;
    private String titolo;
    private BigDecimal importo;
    private String commento;
    private ContoDto conto;
    private CategoriaDto categoria;
    private HashtagDto hashtag;
}
