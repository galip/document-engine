package com.galippala.documentmanagement.bootstrap;

import com.galippala.documentmanagement.application.CommandBus;
import com.galippala.documentmanagement.domain.policy.BusinessHours;
import com.galippala.documentmanagement.domain.policy.CopyPolicy;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.TimeBasedActionPolicy;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import com.galippala.documentmanagement.infrastructure.adapter.in.web.CommandController;
import com.galippala.documentmanagement.infrastructure.adapter.out.persistence.InMemoryNodeRepository;
import com.galippala.documentmanagement.infrastructure.adapter.out.persistence.InMemoryUnitOfWork;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;
import java.util.function.Supplier;

/**
 * Wires the modules together. The domain and the application stay free of Spring: their objects are created here,
 * not found by component scanning.
 */
@Configuration(proxyBeanMethods = false)
class ApplicationConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    /**
     * Gives a new bus over an empty in-memory repository on every call, so every request starts from an empty tree, as
     * every run of the command-line tool did. This also keeps requests that run at the same time apart.
     */
    @Bean
    Supplier<CommandBus> commandBusFactory(Clock clock) {
        return () -> {
            InMemoryNodeRepository repository = new InMemoryNodeRepository();
            PolicyCatalog catalog = new PolicyCatalog(List.of(
                    new TimeBasedActionPolicy(BusinessHours.STANDARD, clock),
                    new UndeletablePolicy(),
                    new CopyPolicy()));
            return new CommandBus(repository, new InMemoryUnitOfWork(repository), catalog);
        };
    }

    @Bean
    CommandController commandController(Supplier<CommandBus> commandBusFactory) {
        return new CommandController(commandBusFactory);
    }
}
