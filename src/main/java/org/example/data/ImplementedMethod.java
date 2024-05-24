package org.example.data;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.util.List;
import java.util.Objects;
import org.example.data.customdeserialization.ImplementedMethodDeserializer;

@JsonDeserialize(using = ImplementedMethodDeserializer.class)
public record ImplementedMethod(Type type, String name, List<CallSite> callSites) {

    @Override
    public String toString() {
        return "ImplementedMethod{" +
            "fullName='" + name + '\'' +
            ", callSites=" + callSites +
            '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ImplementedMethod that = (ImplementedMethod) o;

        if (type.fullName() != null ? !type.fullName().equals(that.type.fullName()) :
            that.type.fullName() != null) {
            return false;
        }
        if (!Objects.equals(name, that.name)) {
            return false;
        }
        return Objects.equals(callSites, that.callSites);
    }

    @Override
    public int hashCode() {
        int result = type.fullName() != null ? type.fullName().hashCode() : 0;
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + (callSites != null ? callSites.hashCode() : 0);
        return result;
    }
}

