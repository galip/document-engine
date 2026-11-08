package com.galippala.documentmanagement.domain.node;

/**
 * The saved state of a node. A repository keeps snapshots instead of the nodes themselves, so a change to a loaded node
 * is only stored when the node is saved again.
 */
public sealed interface NodeSnapshot permits DirectorySnapshot, DocumentSnapshot {

    NodeId id();

    NodeId parentId();
}
