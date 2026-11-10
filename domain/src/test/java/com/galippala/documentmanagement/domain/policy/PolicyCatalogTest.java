package com.galippala.documentmanagement.domain.policy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PolicyCatalogTest {

    private final PolicyCatalog catalog = new PolicyCatalog(List.of(new UndeletablePolicy(), new CopyPolicy()));

    @Test
    void findsEachPolicyByItsId() {
        assertThat(catalog.find(new PolicyId(222))).isInstanceOf(UndeletablePolicy.class);
        assertThat(catalog.find(new PolicyId(333))).isInstanceOf(CopyPolicy.class);
    }

    @Test
    @DisplayName("[CMD-POLICY-1] an unknown policy id is rejected")
    void rejectsAnUnknownPolicyId() {
        PolicyId unknownId = new PolicyId(444);

        assertThatThrownBy(() -> catalog.find(unknownId))
                .isInstanceOf(UnknownPolicyException.class)
                .hasMessage("Unknown policy: 444");
    }

    @Test
    void aPolicyIdCanBeRegisteredOnlyOnce() {
        List<Policy> policies = List.of(new CopyPolicy(), new CopyPolicy());

        assertThatThrownBy(() -> new PolicyCatalog(policies))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Policy 333 is registered more than once");
    }
}
