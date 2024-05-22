package org.example;

import java.util.ArrayList;
import org.example.data.ImplementedMethod;
import org.example.data.PackageSummary;
import org.example.data.Type;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

class PackageSummaryExtractor extends ClassVisitor {

    PackageSummary packageSummary;
    Type currentType;

    public static PackageSummaryExtractor create(String gav) {
        var packageSummaryExtractor = new PackageSummaryExtractor();
        packageSummaryExtractor.packageSummary = PackageSummary.create(gav);
        return packageSummaryExtractor;
    }

    protected PackageSummaryExtractor() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName,
                      String[] interfaces) {
        this.currentType = new Type(this.packageSummary, name, superName, interfaces,
            new ArrayList<>());
        super.visit(version, access, name, signature, superName, interfaces);
        this.packageSummary.types().add(this.currentType);
    }

    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature,
                                     String[] exceptions) {
        boolean isAbstract = (access & Opcodes.ACC_ABSTRACT) != 0;
        MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
        final var methodCallVisitor = new MethodCallVisitor(mv);
        if (!isAbstract) {
            this.currentType.implementedMethods().add(new ImplementedMethod(currentType,
                name + descriptor, methodCallVisitor.getCallSites()));
        }
        return methodCallVisitor;
    }

}

