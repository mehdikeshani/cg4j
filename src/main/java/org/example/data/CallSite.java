package org.example.data;

import java.util.List;

public record CallSite(int line, InvokationInstruction invocationInstruction,
                       String targetSignature, List<String> receiverTypes) {
}
