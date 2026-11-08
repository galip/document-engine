package com.galippala.documentmanagement.domain.node;

import java.util.Optional;

public enum DocumentStatus {
    DRAFT,
    REVIEW,
    PUBLISHED;

    public Optional<DocumentStatus> afterApprove() {
        return switch (this) {
            case DRAFT -> Optional.of(REVIEW);
            case REVIEW -> Optional.of(PUBLISHED);
            case PUBLISHED -> Optional.empty();
        };
    }

    public Optional<DocumentStatus> afterReject() {
        return switch (this) {
            case REVIEW -> Optional.of(DRAFT);
            case DRAFT, PUBLISHED -> Optional.empty();
        };
    }

    public Optional<DocumentStatus> afterMakeDraft() {
        return switch (this) {
            case PUBLISHED -> Optional.of(DRAFT);
            case DRAFT, REVIEW -> Optional.empty();
        };
    }

    public boolean allowsContentChange() {
        return this == DRAFT;
    }

    public boolean isLocked() {
        return this == REVIEW;
    }
}
