package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NodeIdTest {

    @Test
    void canBeCreatedWithAPositiveValue() {
        NodeId id = new NodeId(132);

        assertThat(id.value()).isEqualTo(132);
    }

    @Test
    @DisplayName("[ID-2] zero is a valid id, used by the root directory")
    void zeroIsAValidId() {
        NodeId id = new NodeId(0);

        assertThat(id.value()).isZero();
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, Long.MIN_VALUE})
    void rejectsNegativeValues(long negative) {
        assertThatThrownBy(() -> new NodeId(negative))
                .isInstanceOf(InvalidNodeIdException.class)
                .hasMessage("Id can't be negative: " + negative);
    }

    @Test
    @DisplayName("[ID-2] the root id is 0")
    void rootIdIsZero() {
        assertThat(NodeId.ROOT.value()).isZero();
    }

    @Test
    void idsWithTheSameValueAreEqual() {
        assertThat(new NodeId(7)).isEqualTo(new NodeId(7)).hasSameHashCodeAs(new NodeId(7));
    }
}
