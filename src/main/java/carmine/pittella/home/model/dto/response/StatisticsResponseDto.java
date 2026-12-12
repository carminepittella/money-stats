package carmine.pittella.home.model.dto.response;

import carmine.pittella.home.model.enums.IntervalStatsEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Andamento nel tempo per intervallo (GIORNO, SETTIMANA, MESE, ANNO).
 * La chiave interna è il primo giorno dell'intervallo, il valore la somma degli importi.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponseDto {

    private Map<IntervalStatsEnum, Map<LocalDate, BigDecimal>> statsInterval;
    private Map<IntervalStatsEnum, Map<LocalDate, BigDecimal>> statsIntervalIn;
    private Map<IntervalStatsEnum, Map<LocalDate, BigDecimal>> statsIntervalOut;
}
