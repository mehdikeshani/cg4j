package org.example.data;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.example.data.customdeserialization.TypeCustomDeserializer;

@JsonDeserialize(using = TypeCustomDeserializer.class)
public record Type(PackageSummary pkg, String fullName, String superClass,
                   String[] superInterface,
                   List<ImplementedMethod> implementedMethods) {

    @Override
    public String toString() {
        return "Type{" +
            "fullName='" + fullName + '\'' +
            ", superClass='" + superClass + '\'' +
            ", superInterface=" + Arrays.toString(superInterface) +
            ", implementedMethods=" + implementedMethods +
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

        Type type = (Type) o;

        if (pkg.gav() != null ? !pkg.gav().equals(type.pkg.gav()) : type.pkg.gav() != null) {
            return false;
        }
        if (!Objects.equals(fullName, type.fullName)) {
            return false;
        }
        if (!Objects.equals(superClass, type.superClass)) {
            return false;
        }

        if (!Arrays.equals(superInterface, type.superInterface)) {
            return false;
        }
        return Objects.equals(implementedMethods, type.implementedMethods);
    }

    @Override
    public int hashCode() {
        int result = pkg.gav() != null ? pkg.gav().hashCode() : 0;
        result = 31 * result + (fullName != null ? fullName.hashCode() : 0);
        result = 31 * result + (superClass != null ? superClass.hashCode() : 0);
        result = 31 * result + Arrays.hashCode(superInterface);
        result = 31 * result + (implementedMethods != null ? implementedMethods.hashCode() : 0);
        return result;
    }
}


