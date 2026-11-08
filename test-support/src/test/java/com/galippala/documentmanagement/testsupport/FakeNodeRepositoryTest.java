package com.galippala.documentmanagement.testsupport;

import com.galippala.documentmanagement.domain.node.NodeRepository;

class FakeNodeRepositoryTest extends NodeRepositoryContract {

    @Override
    protected NodeRepository createEmptyRepository() {
        return new FakeNodeRepository();
    }
}
