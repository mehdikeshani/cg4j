package org.example;


import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import picocli.CommandLine;

import java.io.IOException;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class Main implements Runnable {

    @CommandLine.Option(names = {"-j", "--inputJarFile"}, description = "Input JAR file to be analyzed")
    String inputJarFile;
    public static void main(String[] args) {
        System.exit(new CommandLine(new Main()).execute(args));
    }

    @Override
    public void run() {
        try {
            // Open the JAR file
            var jarFile = new JarFile(inputJarFile);

            // Get entries
            Enumeration<JarEntry> entries = jarFile.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                // Filter for .class files
                if (entry.getName().endsWith(".class")) {
                    try (var classFileInputStream = jarFile.getInputStream(entry)) {
                        var reader = new ClassReader(classFileInputStream);
                        var visitor = new MethoDefExtractor();
                        reader.accept(visitor, 0);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}