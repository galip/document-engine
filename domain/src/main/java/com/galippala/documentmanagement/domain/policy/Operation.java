package com.galippala.documentmanagement.domain.policy;

/**
 * An operation on a node that a policy can block. Listing a directory is not an operation on its children, so a
 * document can always be listed.
 */
public enum Operation {
    GET_CONTENT,
    SET_CONTENT,
    RENAME,
    MOVE,
    DELETE,
    SET_POLICY,
    APPROVE,
    REJECT,
    MAKE_DRAFT
}
