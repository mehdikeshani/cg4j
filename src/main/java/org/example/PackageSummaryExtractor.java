package org.example;

import org.example.data.AbstractMethod;
import org.example.data.ImplementedMethod;
import org.example.data.PackageSummary;
import org.example.data.Type;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

class PackageSummaryExtractor extends ClassVisitor {

    private PackageSummary packageSummary = PackageSummary.create();

    public PackageSummaryExtractor() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName,
                      String[] interfaces) {
        this.packageSummary.types().add(new Type(name, superName, interfaces));
        super.visit(version, access, name, signature, superName, interfaces);
    }

    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature,
                                     String[] exceptions) {
        System.out.println("Method: " + name + ", Descriptor: " + descriptor);
        boolean isAbstract = (access & Opcodes.ACC_ABSTRACT) != 0;
        String methodType = isAbstract ? "abstract" : "implemented";
//        System.out.println("Visiting " + methodType + " method: " + name);
        MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
        final var methodCallVisitor = new MethodCallVisitor(mv);
        if (isAbstract) {
            packageSummary.abstractMethods().add(new AbstractMethod(name + descriptor));
        } else {
            packageSummary.implementedMethods().add(new ImplementedMethod(name + descriptor,
                methodCallVisitor.getCallSites()));
        }
        return methodCallVisitor;
    }

    public PackageSummary getPackageSummary() {
        return packageSummary;
    }

}

