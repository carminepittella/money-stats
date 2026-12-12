package carmine.pittella.home.bean;

import carmine.pittella.home.model.dto.request.MovimentiFilterRequestDto;
import carmine.pittella.home.model.dto.response.DashboardStatsResponseDto;
import carmine.pittella.home.model.dto.response.StatisticsResponseDto;
import carmine.pittella.home.model.enums.IntervalStatsEnum;
import carmine.pittella.home.repository.MovimentoRepository;
import carmine.pittella.home.repository.MovimentoRepository.DataImporto;
import carmine.pittella.home.repository.MovimentoRepository.Totali;
import carmine.pittella.home.service.StatisticService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;

@ApplicationScoped
@RequiredArgsConstructor
public class StatisticServiceBean implements StatisticService {

    private final MovimentoRepository movimentoRepository;

    @Override
    public DashboardStatsResponseDto riepilogo (Long idUtente, MovimentiFilterRequestDto filtro) {
        // entrate e uscite rispettano i filtri, il saldo è sempre quello attuale (tutti i movimenti)
        Totali totali = movimentoRepository.totali(idUtente, filtro);
        BigDecimal saldo = movimentoRepository.saldoTotale(idUtente);
        return new DashboardStatsResponseDto(totali.entrate(), totali.uscite(), saldo);
    }

    @Override
    public StatisticsResponseDto andamento (Long idUtente, MovimentiFilterRequestDto filtro) {
        Map<IntervalStatsEnum, Map<LocalDate, BigDecimal>> saldo = mappaVuota();
        Map<IntervalStatsEnum, Map<LocalDate, BigDecimal>> entrate = mappaVuota();
        Map<IntervalStatsEnum, Map<LocalDate, BigDecimal>> uscite = mappaVuota();

        for (DataImporto mov : movimentoRepository.dateEImporti(idUtente, filtro)) {
            BigDecimal importo = mov.importo();
            for (IntervalStatsEnum intervallo : IntervalStatsEnum.values()) {
                LocalDate chiave = inizioIntervallo(mov.data(), intervallo);
                saldo.get(intervallo).merge(chiave, importo, BigDecimal::add);
                if (importo.signum() > 0) {
                    entrate.get(intervallo).merge(chiave, importo, BigDecimal::add);
                } else if (importo.signum() < 0) {
                    uscite.get(intervallo).merge(chiave, importo, BigDecimal::add);
                }
            }
        }

        return new StatisticsResponseDto(saldo, entrate, uscite);
    }


    /*========================== PRIVATE ==========================*/

    /** Una mappa ordinata per data per ogni intervallo. */
    private static Map<IntervalStatsEnum, Map<LocalDate, BigDecimal>> mappaVuota () {
        Map<IntervalStatsEnum, Map<LocalDate, BigDecimal>> mappa = new EnumMap<>(IntervalStatsEnum.class);
        for (IntervalStatsEnum intervallo : IntervalStatsEnum.values()) {
            mappa.put(intervallo, new TreeMap<>());
        }
        return mappa;
    }

    /** Primo giorno dell'intervallo che contiene la data (la settimana parte dal lunedì). */
    static LocalDate inizioIntervallo (LocalDate data, IntervalStatsEnum intervallo) {
        return switch (intervallo) {
            case GIORNO -> data;
            case SETTIMANA -> data.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MESE -> data.withDayOfMonth(1);
            case ANNO -> data.withDayOfYear(1);
        };
    }
}
