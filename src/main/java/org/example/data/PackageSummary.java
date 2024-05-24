package org.example.data;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.util.ArrayList;
import java.util.List;
import org.example.data.customdeserialization.PackageSummaryDeserializer;

@JsonDeserialize(using = PackageSummaryDeserializer.class)
public record PackageSummary(String gav, List<Type> types) {

    public static PackageSummary create(String gav) {
        return new PackageSummary(gav, new ArrayList<>());
    }
}

