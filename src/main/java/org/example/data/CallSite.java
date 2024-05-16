package org.example.data;


public record CallSite(int line, InvokationInstruction invocationInstruction,
                       String targetSignature, String receiverType) {
}
