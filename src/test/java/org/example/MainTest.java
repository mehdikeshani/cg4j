package org.example;

import java.io.File;
import java.net.URISyntaxException;
import java.util.Objects;

class MainTest {

    @org.junit.jupiter.api.Test
    void main() throws URISyntaxException {
        final var file =
            new File(Objects.requireNonNull(Thread.currentThread().getContextClassLoader()
                .getResource("app-1.0-SNAPSHOT.jar")).toURI().getPath());
        System.out.println();
    }
}