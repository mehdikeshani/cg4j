package org.example;

import org.example.data.PackageSummary;
import org.objectweb.asm.ClassReader;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ApplicationSummary {

    public static Map<String, PackageSummary> extract(final String inputJarFilePath) {
        var applicationSummary = new HashMap<String, PackageSummary>();
        try {
            // Open the JAR file
            var jarFile = new JarFile(inputJarFilePath);

            // Get entries
            Enumeration<JarEntry> entries = jarFile.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                // Filter for .class files
                if (entry.getName().endsWith(".class")) {
                    try (var classFileInputStream = jarFile.getInputStream(entry)) {
                        var reader = new ClassReader(classFileInputStream);
                        var visitor = new PackageSummaryExtractor();
                        reader.accept(visitor, 0);
                        final var packageSummary = visitor.getPackageSummary();
                        applicationSummary.put(entry.getName(), packageSummary);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return applicationSummary;
    }
}
