package carmine.pittella.home.controller;

import carmine.pittella.home.model.dto.request.MovimentiFilterRequestDto;
import carmine.pittella.home.model.dto.response.DashboardStatsResponseDto;
import carmine.pittella.home.model.dto.response.StatisticsResponseDto;
import carmine.pittella.home.security.UtenteCorrente;
import carmine.pittella.home.service.StatisticService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;

@Path("/statistiche")
@Authenticated
@RequiredArgsConstructor
@Produces(MediaType.APPLICATION_JSON)
public class StatisticheController {

    private final StatisticService statisticService;
    private final UtenteCorrente utenteCorrente;

    /** Entrate, uscite e saldo dei movimenti filtrati (card della dashboard). */
    @GET
    @Path("/riepilogo")
    public DashboardStatsResponseDto riepilogo (@BeanParam MovimentiFilterRequestDto filtro) {
        return statisticService.riepilogo(utenteCorrente.id(), filtro);
    }

    /** Somme per giorno, settimana, mese e anno dei movimenti filtrati (grafici). */
    @GET
    @Path("/andamento")
    public StatisticsResponseDto andamento (@BeanParam MovimentiFilterRequestDto filtro) {
        return statisticService.andamento(utenteCorrente.id(), filtro);
    }
}
