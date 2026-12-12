package carmine.pittella.home.bean;

import carmine.pittella.home.exception.BadRequestException;
import carmine.pittella.home.exception.ForbiddenException;
import carmine.pittella.home.exception.UnauthorizedException;
import carmine.pittella.home.model.dto.UtenteDto;
import carmine.pittella.home.model.dto.request.LoginRequestDto;
import carmine.pittella.home.model.dto.request.RegisterRequestDto;
import carmine.pittella.home.model.dto.response.LoginResponseDto;
import carmine.pittella.home.model.enums.RuoloUtenteEnum;
import carmine.pittella.home.service.AuthService;
import carmine.pittella.home.service.PasswordService;
import carmine.pittella.home.service.UtenteService;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@Slf4j
@ApplicationScoped
@RequiredArgsConstructor
public class AuthBean implements AuthService {

    private static final String CREDENZIALI_ERRATE = "Username e/o password errati";

    private final UtenteService utenteService;
    private final PasswordService passwordService;

    @ConfigProperty(name = "moneystats.registrazione.abilitata")
    boolean registrazioneAbilitata;

    @Override
    public LoginResponseDto login (LoginRequestDto request) {
        UtenteDto utente = utenteService.findByUsername(request.getUsername().trim())
                .filter(u -> passwordService.verifyPassword(request.getPassword(), u.getPassword()))
                .orElseThrow(() -> new UnauthorizedException("LOGIN_ERROR", CREDENZIALI_ERRATE));

        // sub = id utente (usato da UtenteCorrente), upn = username; issuer e durata da application.properties
        String token = Jwt.upn(utente.getUsername())
                .subject(String.valueOf(utente.getId()))
                .groups(utente.getRuolo().name())
                .sign();

        log.info("Login effettuato: {}", utente.getUsername());
        return new LoginResponseDto(utente.getNome(), utente.getCognome(), utente.getUsername(), utente.getRuolo().name(), token);
    }

    @Override
    public LoginResponseDto register (RegisterRequestDto request) {
        if (!registrazioneAbilitata) {
            throw new ForbiddenException("REGISTRAZIONE_DISABILITATA", "La registrazione di nuovi utenti non è attiva");
        }
        if (!request.getPassword().equals(request.getConfermaPassword())) {
            throw new BadRequestException("REGISTRAZIONE", "PASSWORD e CONFERMA PASSWORD non coincidono");
        }

        utenteService.createUtente(UtenteDto.builder()
                .nome(request.getNome().trim())
                .cognome(request.getCognome().trim())
                .username(request.getUsername().trim())
                .ruolo(RuoloUtenteEnum.GENERIC)
                .password(passwordService.cryptPassword(request.getPassword()))
                .build());

        return login(new LoginRequestDto(request.getUsername(), request.getPassword()));
    }
}
