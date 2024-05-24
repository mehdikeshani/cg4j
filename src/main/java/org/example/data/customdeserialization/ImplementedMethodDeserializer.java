package org.example.data.customdeserialization;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.example.data.CallSite;
import org.example.data.ImplementedMethod;
import org.example.data.Type;

public class ImplementedMethodDeserializer extends JsonDeserializer<ImplementedMethod> {
    @Override
    public ImplementedMethod deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        Type type = (Type) ctxt.getAttribute("type");

        String name = node.get("name").asText();
        List<CallSite> callSites = new ArrayList<>();
        for (JsonNode callSiteNode : node.get("callSites")) {
            callSites.add(p.getCodec().treeToValue(callSiteNode, CallSite.class));
        }

        return new ImplementedMethod(type, name, callSites);
    }
}
