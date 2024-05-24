package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Objects;
import org.example.data.PackageSummary;
import org.junit.jupiter.api.Test;

class ObjectMapperFactoryTest {
    public static final ObjectMapper OBJECT_MAPPER = ObjectMapperFactory.createObjectMapper();

    @Test
    void createObjectMapper() throws URISyntaxException, IOException {
        final var file =
            new File(Objects.requireNonNull(Thread.currentThread().getContextClassLoader()
                .getResource("packageSummary.json")).toURI().getPath());

        PackageSummary packageSummary = OBJECT_MAPPER.readValue(file, PackageSummary.class);

        System.out.println(packageSummary);
    }

}