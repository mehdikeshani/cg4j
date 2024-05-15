package org.example;

import java.lang.reflect.Method;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class MethodCallVisitor extends MethodVisitor {

    protected MethodCallVisitor() {
        super(Opcodes.ASM9);
    }

    public MethodCallVisitor(MethodVisitor mv){
        super(Opcodes.ASM9, mv);
    }

    @Override
    public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {

        System.out.println("Method call: " + owner + "." + name + descriptor + " invoketype "+
            getInvocationType(opcode));
        super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
    }

    private String getInvocationType(int opcode) {
        switch (opcode) {
            case Opcodes.INVOKEVIRTUAL:
                return "INVOKEVIRTUAL";
            case Opcodes.INVOKESPECIAL:
                return "INVOKESPECIAL";
            case Opcodes.INVOKESTATIC:
                return "INVOKESTATIC";
            case Opcodes.INVOKEINTERFACE:
                return "INVOKEINTERFACE";
            default:
                return "UNKNOWN";
        }
    }

    @Override
    public void visitLineNumber(int line, Label start) {
        super.visitLineNumber(line, start);
        System.out.println("line "+ line);
    }
}
