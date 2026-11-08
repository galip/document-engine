package com.galippala.documentmanagement.infrastructure.adapter.out.persistence;

import com.galippala.documentmanagement.domain.node.NodeRepository;
import com.galippala.documentmanagement.testsupport.NodeRepositoryContract;

class InMemoryNodeRepositoryTest extends NodeRepositoryContract {

    @Override
    protected NodeRepository createEmptyRepository() {
        return new InMemoryNodeRepository();
    }
}
