package com.galippala.documentmanagement.infrastructure.adapter.out.persistence;

import com.galippala.documentmanagement.domain.node.Directory;
import com.galippala.documentmanagement.domain.node.DirectoryName;
import com.galippala.documentmanagement.domain.node.Node;
import com.galippala.documentmanagement.domain.node.NodeId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryUnitOfWorkTest {

    private InMemoryNodeRepository repository;
    private InMemoryUnitOfWork unitOfWork;

    @BeforeEach
    void createUnitOfWork() {
        repository = new InMemoryNodeRepository();
        unitOfWork = new InMemoryUnitOfWork(repository);
        repository.save(directory(2, 1, "education"));
        repository.save(directory(3, 1, "training"));
    }

    @Test
    void keepsTheChangesAndReturnsTheResultWhenTheWorkSucceeds() {
        String result = unitOfWork.execute(() -> {
            repository.save(directory(4, 1, "archive"));
            return "done";
        });

        assertThat(result).isEqualTo("done");
        assertThat(repository.existsById(new NodeId(4))).isTrue();
    }

    @Test
    @DisplayName("[IO-4] a failed piece of work leaves the stored nodes as they were")
    void undoesEveryChangeWhenTheWorkFails() {
        assertThatThrownBy(() -> unitOfWork.execute(() -> {
                    repository.save(directory(4, 1, "archive"));
                    Directory renamed = (Directory) repository.findById(new NodeId(2)).orElseThrow();
                    renamed.rename(new DirectoryName("courses"));
                    repository.save(renamed);
                    repository.delete(new NodeId(3));
                    throw new IllegalStateException("the work failed");
                }))
                .isInstanceOf(IllegalStateException.class);

        assertThat(repository.existsById(new NodeId(4))).isFalse();
        assertThat(repository.findById(new NodeId(2)).orElseThrow().name()).isEqualTo(new DirectoryName("education"));
        assertThat(repository.existsById(new NodeId(3))).isTrue();
    }

    @Test
    @DisplayName("[CMD-LIST-2] a failed piece of work keeps the order of the children")
    void keepsTheOrderOfTheChildrenWhenTheWorkFails() {
        assertThatThrownBy(() -> unitOfWork.execute(() -> {
                    Node education = repository.findById(new NodeId(2)).orElseThrow();
                    repository.delete(new NodeId(2));
                    repository.save(education);
                    throw new IllegalStateException("the work failed");
                }))
                .isInstanceOf(IllegalStateException.class);

        assertThat(repository.findChildren(new NodeId(1))).extracting(Node::id)
                .containsExactly(new NodeId(2), new NodeId(3));
    }

    @Test
    void throwsTheExceptionOfTheFailedWork() {
        IllegalStateException failure = new IllegalStateException("the work failed");

        assertThatThrownBy(() -> unitOfWork.execute(() -> {
                    throw failure;
                }))
                .isSameAs(failure);
    }

    private static Directory directory(long id, long parentId, String name) {
        return Directory.create(new NodeId(id), new NodeId(parentId), new DirectoryName(name));
    }
}
