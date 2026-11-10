package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.CopyPolicy;
import com.galippala.documentmanagement.domain.policy.Operation;
import com.galippala.documentmanagement.domain.policy.PolicyCatalog;
import com.galippala.documentmanagement.domain.policy.PolicyId;
import com.galippala.documentmanagement.domain.policy.UndeletablePolicy;
import com.galippala.documentmanagement.domain.policy.UnknownPolicyException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OperationGuardTest {

    private final OperationGuard guard =
            new OperationGuard(new PolicyCatalog(List.of(new UndeletablePolicy(), new CopyPolicy())));

    @Test
    void aNodeWithoutPoliciesIsNotBlocked() {
        Document document = document();

        assertThatCode(() -> guard.check(document, Operation.DELETE)).doesNotThrowAnyException();
    }

    @Test
    void aDocumentWithPolicy222CanNotBeDeleted() {
        Document document = document();
        document.setPolicy(new PolicyId(222));

        assertThatThrownBy(() -> guard.check(document, Operation.DELETE))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 has policy 222 and can't be deleted");
    }

    @Test
    @DisplayName("[POL-222-1] a directory with policy 222 can't be deleted")
    void aDirectoryWithPolicy222CanNotBeDeleted() {
        Directory directory = directory();
        directory.setPolicy(new PolicyId(222));

        assertThatThrownBy(() -> guard.check(directory, Operation.DELETE))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Directory 2 has policy 222 and can't be deleted");
    }

    @Test
    void aPolicyThatDoesNotRestrictOperationsBlocksNothing() {
        Document document = document();
        document.setPolicy(new PolicyId(333));

        assertThatCode(() -> guard.check(document, Operation.DELETE)).doesNotThrowAnyException();
    }

    @Test
    void everyPolicyOfTheNodeIsChecked() {
        Document document = document();
        document.setPolicy(new PolicyId(333));
        document.setPolicy(new PolicyId(222));

        assertThatThrownBy(() -> guard.check(document, Operation.DELETE))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Document 132 has policy 222 and can't be deleted");
    }

    @Test
    void aPolicyForDocumentsOnlyCanBeSetOnADocument() {
        Document document = document();

        assertThatCode(() -> guard.checkCanBeSetOn(document, new PolicyId(333))).doesNotThrowAnyException();
    }

    @Test
    void aPolicyForDirectoriesCanBeSetOnADirectory() {
        Directory directory = directory();

        assertThatCode(() -> guard.checkCanBeSetOn(directory, new PolicyId(222))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("[CMD-POLICY-1] a policy for documents only can't be set on a directory")
    void aPolicyForDocumentsOnlyCanNotBeSetOnADirectory() {
        Directory directory = directory();
        PolicyId policyId = new PolicyId(333);

        assertThatThrownBy(() -> guard.checkCanBeSetOn(directory, policyId))
                .isInstanceOf(OperationNotAllowedException.class)
                .hasMessage("Policy 333 can't be set on directories");
    }

    @Test
    @DisplayName("[CMD-POLICY-1] an unknown policy can't be set")
    void anUnknownPolicyCanNotBeSet() {
        Document document = document();
        PolicyId policyId = new PolicyId(444);

        assertThatThrownBy(() -> guard.checkCanBeSetOn(document, policyId))
                .isInstanceOf(UnknownPolicyException.class)
                .hasMessage("Unknown policy: 444");
    }

    private static Document document() {
        return Document.create(new NodeId(132), new NodeId(2), new DocumentName("notes"));
    }

    private static Directory directory() {
        return Directory.create(new NodeId(2), new NodeId(1), new DirectoryName("education"));
    }
}
