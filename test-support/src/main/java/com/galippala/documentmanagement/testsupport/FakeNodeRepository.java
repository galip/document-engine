package com.galippala.documentmanagement.testsupport;

import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.domain.node.NodeSnapshot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A simple {@link NodeRepository} for tests in modules that can't use the infrastructure module. It passes the same
 * {@link NodeRepositoryContract} as the real implementation, so it behaves the same way.
 */
public final class FakeNodeRepository implements NodeRepository {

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
}
