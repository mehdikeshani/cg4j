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
                        var visitor = new MyClassVisitor();
                        reader.accept(visitor, 0);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static class MyClassVisitor extends ClassVisitor {
        public MyClassVisitor() {
            super(Opcodes.ASM9);
        }

        @Override
        public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
            System.out.println("Class: " + name);
            System.out.println("Superclass: " + superName);
            super.visit(version, access, name, signature, superName, interfaces);
        }

        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            System.out.println("Method: " + name + ", Descriptor: " + descriptor);
            // Optionally, return a MethodVisitor to visit the method's bytecode, or return null if you don't need to visit the bytecode.
            return null;
        }

    }

}