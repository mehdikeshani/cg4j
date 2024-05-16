package org.example;

import java.util.ArrayList;
import java.util.List;
import org.example.data.CallSite;
import org.example.data.InvokationInstruction;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class MethodCallVisitor extends MethodVisitor {
    private List<CallSite> callSites = new ArrayList<>();
    private int currentLineNumber = -1;

    public List<CallSite> getCallSites() {
        return callSites;
    }

    protected MethodCallVisitor() {
        super(Opcodes.ASM9);
    }

    public MethodCallVisitor(MethodVisitor mv){
        super(Opcodes.ASM9, mv);
    }

    @Override
    public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {

//        System.out.println("Method call: " + owner + "." + name + descriptor + " invoketype "+
//            getInvocationType(opcode));
        callSites.add(new CallSite(this.currentLineNumber,
            getInvocationType(opcode), name+descriptor, owner));
        super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
    }

    private InvokationInstruction getInvocationType(int opcode) {
        return switch (opcode) {
            case Opcodes.INVOKEVIRTUAL -> InvokationInstruction.VIRTUAL;
            case Opcodes.INVOKESPECIAL -> InvokationInstruction.SPECIAL;
            case Opcodes.INVOKESTATIC -> InvokationInstruction.STATIC;
            case Opcodes.INVOKEINTERFACE -> InvokationInstruction.INTERFACE;
            default -> InvokationInstruction.UNKNOWN;
        };
    }

    @Override
    public void visitLineNumber(int line, Label start) {
        super.visitLineNumber(line, start);
        this.currentLineNumber = line;
//        System.out.println("line "+ line);
    }
}
