package com.galippala.documentmanagement.bootstrap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DocumentManagementApplication {

    public void run(Path inputFile, Path outputFile) throws IOException {
        Files.writeString(outputFile, "");
    }
}
