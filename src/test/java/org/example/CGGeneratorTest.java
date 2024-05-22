package org.example;

import it.unimi.dsi.fastutil.longs.LongLongPair;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.jar.JarFile;
import org.example.data.ImplementedMethod;
import org.example.data.PackageSummary;
import org.junit.jupiter.api.Test;

class CGGeneratorTest {

    @Test
    void mergeWithCHA() throws URISyntaxException, IOException {
        final var names = List.of("app-1.0-SNAPSHOT.jar", "dep1-1.0-SNAPSHOT.jar",
            "dep2-1.0-SNAPSHOT.jar");
        List<PackageSummary> packageSummaries = new ArrayList<>();
        for (final var name : names) {
            final var file =
                new File(Objects.requireNonNull(Thread.currentThread().getContextClassLoader()
                    .getResource(name)).toURI().getPath());
            packageSummaries.add(Main.toPckgSummary(new JarFile(file), name));

        }
        final var cgGenerator = CGGenerator.createCGGenerator(packageSummaries);
        final var cg = cgGenerator.mergeAllDeps();
        for (LongLongPair edge : cg) {
            final var source =
                cgGenerator.getUniversalClassHierarchy().id2Method().get(edge.firstLong());
            final var target =
                cgGenerator.getUniversalClassHierarchy().id2Method().get(edge.secondLong());
            final var sourceFQN = getFQN(source);
            final var targetFQN = getFQN(target);
            System.out.println(sourceFQN + " => "+ targetFQN);
        }

    }

    private String getFQN(ImplementedMethod source) {
        return source.type().pkg().gav() + "|" + source.type().fullName() + "|" + source.name();
    }
}