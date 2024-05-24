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
    void mergeTimeAndSizeStats() throws URISyntaxException, IOException {
        final var names = List.of("app-1.0-SNAPSHOT.jar", "dep1-1.0-SNAPSHOT.jar",
            "dep2-1.0-SNAPSHOT.jar");
        List<PackageSummary> packageSummaries = getPackageSummaries(names);

        List<Long> times = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            final var start = System.currentTimeMillis();
            final var cgGenerator1 = CGGenerator.createCGGenerator(packageSummaries);
            final var cg1 = cgGenerator1.mergeAllDeps();

            if(i>10) {
                times.add(System.currentTimeMillis() - start);
            }

        }
        System.out.println("avg :" + times.stream().mapToLong(Long::longValue).average().orElse(0.0));

        final var cgGenerator = CGGenerator.createCGGenerator(packageSummaries);
        final var cg = cgGenerator.mergeAllDeps();

        System.out.println("size : " + cg.size());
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

    private List<PackageSummary> getPackageSummaries(List<String> names)
        throws URISyntaxException, IOException {
        List<PackageSummary> packageSummaries = new ArrayList<>();
        for (final var name : names) {
            final var file =
                new File(Objects.requireNonNull(Thread.currentThread().getContextClassLoader()
                    .getResource(name)).toURI().getPath());
            packageSummaries.add(Main.toPckgSummary(new JarFile(file), name));

        }
        return packageSummaries;
    }

    private String getFQN(ImplementedMethod source) {
        return source.type().pkg().gav() + "|" + source.type().fullName() + "|" + source.name();
    }
}