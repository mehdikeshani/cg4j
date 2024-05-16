package org.example.data;

import java.util.ArrayList;
import java.util.List;

public record PackageSummary(List<Type> types, List<ImplementedMethod> implementedMethods,
                             List<AbstractMethod> abstractMethods) {
    public static PackageSummary create() {
        return new PackageSummary(new ArrayList<>(),new ArrayList<>(),new ArrayList<>());
    }
}
