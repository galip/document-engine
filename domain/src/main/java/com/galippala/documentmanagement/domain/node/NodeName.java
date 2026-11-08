package com.galippala.documentmanagement.domain.node;

import com.galippala.documentmanagement.domain.shared.ValueObject;

public sealed interface NodeName extends ValueObject permits DirectoryName, DocumentName {

    String value();
}
