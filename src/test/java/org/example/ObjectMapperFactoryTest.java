package org.example;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Objects;
import org.example.data.MethodDefinition;
import org.junit.jupiter.api.Test;

class ObjectMapperFactoryTest {
    public static final ObjectMapper OBJECT_MAPPER = ObjectMapperFactory.createObjectMapper();

    @Test
    void createObjectMapper() throws URISyntaxException, IOException {
        final var file =
            new File(Objects.requireNonNull(Thread.currentThread().getContextClassLoader()
                .getResource("methodInvokationExample.json")).toURI().getPath());
        final var methodDefinition = OBJECT_MAPPER.readValue(file, MethodDefinition.class);
        System.out.println();

    }
}