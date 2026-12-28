package ma.ens.tp8monitoring.service;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class DemoService {
    private static final Logger logger = LoggerFactory.getLogger(DemoService.class);
    private final Counter requests;
    public DemoService(MeterRegistry registry) {
        requests = Counter.builder("custom.requests.count").description("Nombre de traitements demandés").register(registry);
    }
    public String processData(long delayMs, boolean fail) {
        requests.increment();
        logger.info("Démarrage du traitement des données (delayMs={})",delayMs);
        try {
            Thread.sleep(delayMs);
            if(fail) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Erreur de démonstration");
            logger.info("Traitement terminé avec succès");
            return "Traitement effectué";
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Traitement interrompu",e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Traitement interrompu");
        } catch(ResponseStatusException e) {
            logger.error("Erreur de démonstration dans le traitement");
            throw e;
        }
    }
}
