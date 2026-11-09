package com.galippala.documentmanagement.domain.policy;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CopyPolicyTest {

    private final CopyPolicy policy = new CopyPolicy();

    @Test
    void hasTheId333() {
        assertThat(policy.id()).isEqualTo(new PolicyId(333));
    }

    @Test
    void canNotBeSetOnDirectories() {
        assertThat(policy.canBeSetOnDirectories()).isFalse();
    }

    @Test
    void copiesTheDocumentInsteadOfMovingIt() {
        assertThat(policy).isInstanceOf(CopyOnMove.class);
    }
}
