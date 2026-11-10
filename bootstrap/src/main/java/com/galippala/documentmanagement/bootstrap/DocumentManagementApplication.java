package com.galippala.documentmanagement.bootstrap;

import com.galippala.documentmanagement.application.CommandBus;
import com.galippala.documentmanagement.domain.policy.BusinessHours;
import com.galippala.documentmanagement.domain.policy.CopyPolicy;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.TimeBasedActionPolicy;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import com.galippala.documentmanagement.infrastructure.adapter.in.file.FileCommandRunner;
import com.galippala.documentmanagement.infrastructure.adapter.out.persistence.InMemoryNodeRepository;
import com.galippala.documentmanagement.infrastructure.adapter.out.persistence.InMemoryUnitOfWork;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

public final class DocumentManagementApplication {

    @SuppressWarnings("java:S106") // A command-line tool prints its usage message to standard error, not to a log.
    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("Usage: java -jar document-management.jar <input file> <output file>");
            System.exit(1);
        }
        new DocumentManagementApplication().run(Path.of(args[0]), Path.of(args[1]));
    }

    public void run(Path inputFile, Path outputFile) throws IOException {
        InMemoryNodeRepository repository = new InMemoryNodeRepository();
        PolicyCatalog catalog = new PolicyCatalog(List.of(
                new TimeBasedActionPolicy(BusinessHours.STANDARD, Clock.systemDefaultZone()),
                new UndeletablePolicy(),
                new CopyPolicy()));
        CommandBus bus = new CommandBus(repository, new InMemoryUnitOfWork(repository), catalog);
        new FileCommandRunner(bus).run(inputFile, outputFile);
    }
}
