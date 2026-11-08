package com.galippala.documentmanagement.domain.policy;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PolicyIdTest {

    @Test
    void holdsTheGivenValue() {
        assertThat(new PolicyId(222).value()).isEqualTo(222);
    }

    @Test
    void idsWithTheSameValueAreEqual() {
        assertThat(new PolicyId(222)).isEqualTo(new PolicyId(222)).hasSameHashCodeAs(new PolicyId(222));
    }
}
