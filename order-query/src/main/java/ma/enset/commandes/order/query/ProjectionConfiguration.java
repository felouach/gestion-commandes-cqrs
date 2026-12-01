package ma.enset.commandes.order.query;

import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProjectionConfiguration {
    @Bean
    ConfigurerModule retryProjectionOnFailure() {
        return configurer -> configurer.eventProcessing().registerListenerInvocationErrorHandler(
                "order-projection", configuration -> PropagatingErrorHandler.instance());
    }
}
