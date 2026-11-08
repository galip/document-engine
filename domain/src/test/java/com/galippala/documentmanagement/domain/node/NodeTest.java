package com.galippala.documentmanagement.domain.node;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NodeTest {

    @Test
    void restoresADirectoryFromADirectorySnapshot() {
        DirectorySnapshot snapshot =
                Directory.create(new NodeId(2), new NodeId(1), new DirectoryName("education")).snapshot();

        Node restored = Node.restore(snapshot);

        assertThat(restored).isInstanceOf(Directory.class);
        assertThat(restored.snapshot()).isEqualTo(snapshot);
    }

    @Test
    void restoresADocumentFromADocumentSnapshot() {
        DocumentSnapshot snapshot =
                Document.create(new NodeId(132), new NodeId(2), new DocumentName("notes")).snapshot();

        Node restored = Node.restore(snapshot);

        assertThat(restored).isInstanceOf(Document.class);
        assertThat(restored.snapshot()).isEqualTo(snapshot);
    }
}
