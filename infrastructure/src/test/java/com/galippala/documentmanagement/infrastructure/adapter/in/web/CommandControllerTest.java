package com.galippala.documentmanagement.infrastructure.adapter.in.web;

import com.galippala.documentmanagement.application.CommandBus;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import com.galippala.documentmanagement.infrastructure.adapter.out.persistence.InMemoryNodeRepository;
import com.galippala.documentmanagement.infrastructure.adapter.out.persistence.InMemoryUnitOfWork;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CommandControllerTest {

    private final CommandController controller = new CommandController(() -> {
        InMemoryNodeRepository repository = new InMemoryNodeRepository();
        return new CommandBus(
                repository, new InMemoryUnitOfWork(repository), new PolicyCatalog(List.of(new UndeletablePolicy())));
    });

    @Test
    @DisplayName("[IO-1] one result line is written for every command, in the same order")
    void answersWithOneResultLineForEveryCommand() {
        ResponseEntity<String> response = controller.execute("""
                {"command":"create","payload":{"path":"/","metadata":{"id":1,"name":"HR","type":"DIRECTORY","policies":[]}}}

                {"command":"list","payload":{"path":"/"}}
                """);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_NDJSON);
        assertThat(response.getBody()).isEqualTo("""
                {"result":true,"message":"Directory HR created"}
                {"result":true,"message":{"children":[{"id":1,"name":"HR","type":"DIRECTORY","policies":[]}]}}
                """);
    }

    @Test
    @DisplayName("[IO-1] a request without a body gets an empty answer")
    void answersARequestWithoutABodyWithNothing() {
        ResponseEntity<String> response = controller.execute(null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void everyRequestStartsFromAnEmptyTree() {
        String createHr = "{\"command\":\"create\",\"payload\":{\"path\":\"/\",\"metadata\":"
                + "{\"id\":1,\"name\":\"HR\",\"type\":\"DIRECTORY\",\"policies\":[]}}}";

        controller.execute(createHr);
        ResponseEntity<String> second = controller.execute(createHr);

        assertThat(second.getBody()).isEqualTo("{\"result\":true,\"message\":\"Directory HR created\"}\n");
    }
}
