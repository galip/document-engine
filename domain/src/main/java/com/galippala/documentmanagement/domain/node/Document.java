package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.policy.PolicyId;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class Document implements Node {

    private final NodeId id;
    private NodeId parentId;
    private DocumentName name;
    private DocumentStatus status;
    private DocumentContent content;
    private final Set<PolicyId> policies;

    private Document(
            NodeId id,
            NodeId parentId,
            DocumentName name,
            DocumentStatus status,
            DocumentContent content,
            Set<PolicyId> policies) {
        this.id = id;
        this.parentId = parentId;
        this.name = name;
        this.status = status;
        this.content = content;
        this.policies = policies;
    }

    public static Document create(NodeId id, NodeId parentId, DocumentName name) {
        if (NodeId.ROOT.equals(parentId)) {
            throw new OperationNotAllowedException("Documents can't be created directly under root");
        }

        return new Document(id, parentId, name, DocumentStatus.DRAFT, new DocumentContent(""), new LinkedHashSet<>());
    }

    public static Document restore(DocumentSnapshot snapshot) {
        return new Document(
                snapshot.id(),
                snapshot.parentId(),
                snapshot.name(),
                snapshot.status(),
                snapshot.content(),
                new LinkedHashSet<>(snapshot.policies()));
    }

    public void approve() {
        status = status.afterApprove().orElseThrow(() -> notAllowed("can't be approved"));
    }

    public void reject() {
        status = status.afterReject().orElseThrow(() -> notAllowed("can't be rejected"));
    }

    public void makeDraft() {
        if (NodeId.ROOT.equals(parentId)) {
            throw new OperationNotAllowedException(
                    "Document " + id.value() + " is directly under root and can't be made draft");
        }
        status = status.afterMakeDraft().orElseThrow(() -> notAllowed("can't be made draft"));
        policies.clear();
    }

    public void setContent(DocumentContent newContent) {
        if (!status.allowsContentChange()) {
            throw notAllowed("its content can't be changed");
        }
        content = newContent;
    }

    public void rename(DocumentName newName) {
        if (status.isLocked()) {
            throw notAllowed("can't be renamed");
        }
        name = newName;
    }

    @Override
    public void moveTo(NodeId newParentId) {
        checkCanBeMovedTo(newParentId);
        parentId = newParentId;
    }

    /**
     * Creates a copy of this document with the given id under the given parent. The original doesn't change. A copy
     * replaces a move, so the same checks as a move are done first.
     */
    public Document copyAs(NodeId newId, NodeId newParentId) {
        checkCanBeMovedTo(newParentId);
        return new Document(newId, newParentId, name, status, content, new LinkedHashSet<>(policies));
    }

    public void checkCanBeDeleted() {
        if (status.isLocked()) {
            throw notAllowed("can't be deleted");
        }
    }

    public void checkCanBeMoved() {
        if (status.isLocked()) {
            throw notAllowed("can't be moved");
        }
    }

    @Override
    public void setPolicy(PolicyId policyId) {
        if (status.isLocked()) {
            throw notAllowed("policies can't be set on it");
        }
        policies.add(policyId);
    }

    @Override
    public DocumentSnapshot snapshot() {
        return new DocumentSnapshot(id, parentId, name, status, content, List.copyOf(policies));
    }

    @Override
    public NodeId id() {
        return id;
    }

    @Override
    public NodeId parentId() {
        return parentId;
    }

    @Override
    public DocumentName name() {
        return name;
    }

    public DocumentStatus status() {
        return status;
    }

    public DocumentContent content() {
        return content;
    }

    @Override
    public Set<PolicyId> policies() {
        return Collections.unmodifiableSet(policies);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Document document && id.equals(document.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    private void checkCanBeMovedTo(NodeId newParentId) {
        checkCanBeMoved();
        if (status == DocumentStatus.DRAFT && NodeId.ROOT.equals(newParentId)) {
            throw new OperationNotAllowedException("A DRAFT document can't be moved to root");
        }
    }

    private OperationNotAllowedException notAllowed(String reason) {
        return new OperationNotAllowedException("Document " + id.value() + " is in " + status + " and " + reason);
    }
}
