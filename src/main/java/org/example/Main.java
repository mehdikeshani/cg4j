package org.example;

import org.example.data.PackageSummary;
import org.objectweb.asm.ClassReader;
import picocli.CommandLine;

import java.io.IOException;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class Main implements Runnable {

    @CommandLine.Option(names = {"-j", "--inputJarFile"}, description = "Input JAR file to be analyzed")
    String inputJarFile;
    @CommandLine.Option(names = {"-gav", "--gav"}, description = "gav of package")
    String gav;
    public static void main(String[] args) {
        System.exit(new CommandLine(new Main()).execute(args));
    }

    @Override
    public void run() {
        try {
            // Open the JAR file
            var jarFile = new JarFile(inputJarFile);

            // Get entries
            final var packageSummary = toPckgSummary(jarFile, gav);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static PackageSummary toPckgSummary(JarFile jarFile, String gav) throws IOException {
        Enumeration<JarEntry> entries = jarFile.entries();
        var visitor = new PackageSummaryExtractor().create(gav);

        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            // Filter for .class files
            if (entry.getName().endsWith(".class")) {
                try (var classFileInputStream = jarFile.getInputStream(entry)) {
                    var reader = new ClassReader(classFileInputStream);
                    reader.accept(visitor, 0);
                }
            }
        }
        return visitor.packageSummary;
    }

}