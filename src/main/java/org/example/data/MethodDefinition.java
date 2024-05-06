package org.example.data;

import java.util.Set;

public record MethodDefinition(String sourceUri, Set<CallSite> callSites) {}
