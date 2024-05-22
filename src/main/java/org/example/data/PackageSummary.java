package org.example.data;

import java.util.ArrayList;
import java.util.List;

public record PackageSummary(String gav, List<Type> types) {
    public static PackageSummary create(String gav) {
        return new PackageSummary(gav, new ArrayList<>());
    }
}
