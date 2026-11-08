package com.galippala.documentmanagement.domain.policy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class UndeletablePolicyTest {

    private final UndeletablePolicy policy = new UndeletablePolicy();

    @Test
    void hasTheId222() {
        assertThat(policy.id()).isEqualTo(new PolicyId(222));
    }

    @Test
    void canBeSetOnDirectories() {
        assertThat(policy.canBeSetOnDirectories()).isTrue();
    }

    @Test
    void blocksDelete() {
        assertThat(policy.reasonToBlock(Operation.DELETE)).contains("can't be deleted");
    }

    @ParameterizedTest
    @DisplayName("[POL-222-3] no operation other than delete is blocked")
    @EnumSource(value = Operation.class, names = "DELETE", mode = EnumSource.Mode.EXCLUDE)
    void doesNotBlockAnyOtherOperation(Operation operation) {
        assertThat(policy.reasonToBlock(operation)).isEmpty();
    }
}
