package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.PolicyId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DirectoryTest {

    @Test
    void isCreatedWithTheGivenIdParentAndName() {
        Directory directory = Directory.create(new NodeId(2), new NodeId(1), new DirectoryName("education"));

        assertThat(directory.id()).isEqualTo(new NodeId(2));
        assertThat(directory.parentId()).isEqualTo(new NodeId(1));
        assertThat(directory.name()).isEqualTo(new DirectoryName("education"));
    }

    @Test
    @DisplayName("[ROOT-1] a directory can be created directly under root")
    void canBeCreatedDirectlyUnderRoot() {
        Directory directory = Directory.create(new NodeId(1), NodeId.ROOT, new DirectoryName("HR"));

        assertThat(directory.parentId()).isEqualTo(NodeId.ROOT);
    }

    @Test
    void startsWithoutPolicies() {
        assertThat(newDirectory().policies()).isEmpty();
    }

    @Test
    @DisplayName("[CMD-RENAME-1] a directory can be renamed")
    void canBeRenamed() {
        Directory directory = newDirectory();

        directory.rename(new DirectoryName("training"));

        assertThat(directory.name()).isEqualTo(new DirectoryName("training"));
    }

    @Test
    void canBeMovedToAnotherDirectory() {
        Directory directory = newDirectory();

        directory.moveTo(new NodeId(5));

        assertThat(directory.parentId()).isEqualTo(new NodeId(5));
    }

    @Test
    void aPolicyCanBeSet() {
        Directory directory = newDirectory();

        directory.setPolicy(new PolicyId(222));

        assertThat(directory.policies()).containsExactly(new PolicyId(222));
    }

    @Test
    @DisplayName("[CMD-POLICY-2] setting a policy that is already set changes nothing")
    void settingTheSamePolicyAgainChangesNothing() {
        Directory directory = newDirectory();
        directory.setPolicy(new PolicyId(222));

        directory.setPolicy(new PolicyId(222));

        assertThat(directory.policies()).containsExactly(new PolicyId(222));
    }

    @Test
    void policiesCanNotBeChangedFromOutside() {
        Set<PolicyId> policies = newDirectory().policies();

        assertThatThrownBy(() -> policies.add(new PolicyId(222))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void directoriesWithTheSameIdAreEqual() {
        Directory directory = Directory.create(new NodeId(2), new NodeId(1), new DirectoryName("education"));
        Directory sameIdElsewhere = Directory.create(new NodeId(2), new NodeId(5), new DirectoryName("training"));

        assertThat(directory).isEqualTo(sameIdElsewhere).hasSameHashCodeAs(sameIdElsewhere);
    }

    @Test
    void directoriesWithDifferentIdsAreNotEqual() {
        Directory directory = Directory.create(new NodeId(2), new NodeId(1), new DirectoryName("education"));
        Directory otherDirectory = Directory.create(new NodeId(3), new NodeId(1), new DirectoryName("education"));

        assertThat(directory).isNotEqualTo(otherDirectory);
    }

    private static Directory newDirectory() {
        return Directory.create(new NodeId(2), new NodeId(1), new DirectoryName("education"));
    }
}
