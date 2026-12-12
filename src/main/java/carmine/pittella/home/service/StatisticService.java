package carmine.pittella.home.service;

import carmine.pittella.home.model.dto.request.MovimentiFilterRequestDto;
import carmine.pittella.home.model.dto.response.DashboardStatsResponseDto;
import carmine.pittella.home.model.dto.response.StatisticsResponseDto;

public interface StatisticService {

    /** Totale entrate, uscite e saldo dei movimenti filtrati. */
    DashboardStatsResponseDto riepilogo (Long idUtente, MovimentiFilterRequestDto filtro);

    /** Somme per giorno, settimana, mese e anno dei movimenti filtrati. */
    StatisticsResponseDto andamento (Long idUtente, MovimentiFilterRequestDto filtro);
}
