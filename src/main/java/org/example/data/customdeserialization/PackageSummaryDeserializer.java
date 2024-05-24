package org.example.data.customdeserialization;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.example.data.PackageSummary;
import org.example.data.Type;

public class PackageSummaryDeserializer extends JsonDeserializer<PackageSummary> {
    @Override
    public PackageSummary deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        String gav = node.get("gav").asText();

        PackageSummary packageSummary = new PackageSummary(gav, new ArrayList<>());

        ObjectMapper mapper = (ObjectMapper) p.getCodec();

        for (JsonNode typeNode : node.get("types")) {
            Type type = mapper.readerFor(Type.class)
                .withAttribute("packageSummary", packageSummary)
                .readValue(typeNode);
            ((List<Type>) packageSummary.types()).add(type);
        }

        return packageSummary;
    }
}
