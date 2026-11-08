package com.galippala.documentmanagement.infrastructure.adapter.out.persistence;

import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.NodeSnapshot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps the nodes in memory, so every run starts with an empty tree. It stores snapshots, not the nodes themselves: a
 * node that is found is a new object, and changing it doesn't change what is stored until it is saved.
 *
 * <p>The snapshots are kept in the order they were added. A node that moves to another parent is removed and added
 * again, so it goes to the end of its new parent's children. Commands run one by one, so this class is not thread-safe.
 */
public final class InMemoryNodeRepository implements NodeRepository {

    private final Map<NodeId, NodeSnapshot> snapshots = new LinkedHashMap<>();

    @Override
    public Optional<Node> findById(NodeId id) {
        return Optional.ofNullable(snapshots.get(id)).map(Node::restore);
    }

    @Override
    public List<Node> findChildren(NodeId parentId) {
        return snapshots.values().stream()
                .filter(snapshot -> snapshot.parentId().equals(parentId))
                .map(Node::restore)
                .toList();
    }

    @Override
    public boolean existsById(NodeId id) {
        return snapshots.containsKey(id);
    }

    @Override
    public void save(Node node) {
        NodeSnapshot snapshot = node.snapshot();
        NodeSnapshot previous = snapshots.get(node.id());
        if (previous != null && !previous.parentId().equals(snapshot.parentId())) {
            snapshots.remove(node.id());
        }
        snapshots.put(node.id(), snapshot);
    }

    @Override
    public void delete(NodeId id) {
        snapshots.remove(id);
    }

    @Override
    public NodeId nextId() {
        long biggest = snapshots.keySet().stream()
                .mapToLong(NodeId::value)
                .max()
                .orElse(NodeId.ROOT.value());
        return new NodeId(biggest + 1);
    }

    Map<NodeId, NodeSnapshot> copyOfState() {
        return new LinkedHashMap<>(snapshots);
    }

    void restoreState(Map<NodeId, NodeSnapshot> state) {
        snapshots.clear();
        snapshots.putAll(state);
    }
}
