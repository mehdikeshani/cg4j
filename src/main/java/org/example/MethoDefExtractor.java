package org.example;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.example.data.CallSite;
import org.example.data.MethodDefinition;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

class MethoDefExtractor extends ClassVisitor {

    private int visitedMethodsCounter = 0;
    private Long2ObjectOpenHashMap<MethodDefinition> methodsMap = new Long2ObjectOpenHashMap<>();

    public MethoDefExtractor() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        System.out.println("Class: " + name);
        System.out.println("Superclass: " + superName);
        String interfs = "";
        for (String anInterface : interfaces) {
            interfs = anInterface + ",";
        }
        System.out.println("SuperInterfaces: " + interfs);
        super.visit(version, access, name, signature, superName, interfaces);
    }

    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        System.out.println("Method: " + name + ", Descriptor: " + descriptor);
        var mcVisitor = new MethodCallVisitor();
        MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
        return new MethodCallVisitor(mv);
//        methodsMap.put(visitedMethodsCounter, new MethodDefinition(name, descriptor, signature));
//        visitedMethodsCounter++;
        // Optionally, return a MethodVisitor to visit the method's bytecode, or return null if you don't need to visit the bytecode.
//        return null;
    }

    public int getCurrentVisitedMethodsCounter() {
        return visitedMethodsCounter;
    }

}

