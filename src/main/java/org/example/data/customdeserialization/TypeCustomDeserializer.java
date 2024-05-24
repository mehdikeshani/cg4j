package org.example.data.customdeserialization;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.example.data.ImplementedMethod;
import org.example.data.PackageSummary;
import org.example.data.Type;

public class TypeCustomDeserializer extends JsonDeserializer<Type> {
    @Override
    public Type deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        PackageSummary packageSummary = (PackageSummary) ctxt.getAttribute("packageSummary");

        String fullName = node.get("fullName").asText();
        String superClass = node.get("superClass").asText();
        String[] superInterface = p.getCodec().treeToValue(node.get("superInterface"), String[].class);

        Type type = new Type(packageSummary, fullName, superClass, superInterface, new ArrayList<>());

        ObjectReader mapper = (ObjectReader) p.getCodec();

        for (JsonNode methodNode : node.get("implementedMethods")) {
            ImplementedMethod method = mapper.withAttribute("type", type).readValue(methodNode,
                ImplementedMethod.class);
            ((List<ImplementedMethod>) type.implementedMethods()).add(method);
        }

        return type;
    }
}
