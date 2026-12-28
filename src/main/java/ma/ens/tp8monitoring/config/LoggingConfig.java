package ma.ens.tp8monitoring.config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class LoggingConfig {
    private static final Logger logger=LoggerFactory.getLogger(LoggingConfig.class);
    @Bean ApplicationRunner monitoringReady(){
        return args -> logger.info("Supervision Actuator et journalisation activées");
    }
}
