package org.example;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.example.data.ImplementedMethod;
import org.example.data.PackageSummary;
import org.example.data.UniversalClassHierarchy;

public class ClassHierarchyCreator {
    public static final String OBJECT_TYPE = "/java.lang/Object";
    private static BiMap<Long, ImplementedMethod> id2Method;
    private static Map<String, Map<String, Long>> definedType2Sig2Id;

    public static UniversalClassHierarchy createClassHierarchy(
        final List<PackageSummary> dependencySet) {

        var universalParents = createUniversalParents(dependencySet);
        var universalChildren = createUniversalChildren(universalParents);
        createDefinedMethods(dependencySet);
        propagateInheritedMethodsToImplementedMethods(universalParents, universalChildren, definedType2Sig2Id);
        return new UniversalClassHierarchy(universalParents, universalChildren,
            definedType2Sig2Id, id2Method);
    }

    private static void createDefinedMethods(
        final List<PackageSummary> dependencySet) {
        definedType2Sig2Id = new Object2ObjectOpenHashMap<>();
        id2Method = HashBiMap.create();
        long id = 0;
        for (final var ps : dependencySet) {
            for (final var entry : ps.types()) {
                final var typeUri = entry.fullName();

                for (final var definedMethod : entry.implementedMethods()) {
                    definedType2Sig2Id.computeIfAbsent(typeUri, k -> new Object2ObjectOpenHashMap<>())
                        .putIfAbsent(definedMethod.name(), id);
                    id2Method.put(id++, definedMethod);
                }
            }
        }
    }

    private static Map<String, Set<String>> createUniversalChildren(
        final Map<String, List<String>> universalParents) {
        Map<String, Set<String>> result = new Object2ObjectOpenHashMap<>();
        for (final var curr : universalParents.entrySet()) {
            for (final var parent : curr.getValue()) {
                var children = result.get(parent);
                if (children == null) {
                    children = new ObjectOpenHashSet<>();
                }
                children.add(curr.getKey());
                result.put(parent, children);
            }
        }
        return result;
    }

    private static Map<String, List<String>> createUniversalParents(
        final List<PackageSummary> dependencySet) {
        final var type2Parents = createType2Parents(dependencySet);
        Map<String, List<String>> result = new Object2ObjectOpenHashMap<>();
        for (final var type : type2Parents.keySet()) {
            final List<String> allParents = new ObjectArrayList<>();
            final Set<String> allInterfaces = new ObjectOpenHashSet<>();
            addAllSupers(type, type2Parents, allParents, allInterfaces);
            allParents.add(OBJECT_TYPE);
            allParents.addAll(allInterfaces);
            result.put(type, allParents);
        }
        return result;
    }

    private static void addAllSupers(final String curType,
                                     final Map<String, Pair<String, Set<String>>> types2Parents,
                                     List<String> AllParents,
                                     Set<String> allSuperInterfaces) {
        final var parentClass = types2Parents.get(curType).key();
        if (!parentClass.equals(OBJECT_TYPE)) {
            AllParents.add(parentClass);
            if (types2Parents.containsKey(parentClass)) {
                addAllSupers(parentClass, types2Parents, AllParents, allSuperInterfaces);
            }
        }

        final var superInterfaces = types2Parents.get(curType).value();
        allSuperInterfaces.addAll(superInterfaces);
        for (final var superInterface : superInterfaces) {
            if (types2Parents.containsKey(superInterface)) {
                addAllSupers(superInterface, types2Parents, AllParents, allSuperInterfaces);
            }
        }
    }

    private static Map<String, Pair<String, Set<String>>> createType2Parents(
        final List<PackageSummary> dependencies) {
        Map<String, Pair<String, Set<String>>> result = new Object2ObjectOpenHashMap<>();
        for (final var aPackage : dependencies) {
            for (final var type : aPackage.types()) {
                String superClass = OBJECT_TYPE;
                if (!type.superClass().isEmpty()) {
                    superClass = type.superClass();
                }
                result.put(type.fullName(),
                    Pair.of(superClass,
                        Arrays.stream(type.superInterface()).collect(Collectors.toSet())));
            }
        }
        return result;
    }

    private static void propagateInheritedMethodsToImplementedMethods(
        Map<String, List<String>> universalParents,
        Map<String, Set<String>> universalChildren,
        Map<String, Map<String, Long>> definedType2Sig2Id) {
        for (final var cur : definedType2Sig2Id.entrySet()) {
            final var curUri = cur.getKey();
            for (final var curMethodSig2Id : definedType2Sig2Id.get(curUri).entrySet()) {
                final var curMethodSig = curMethodSig2Id.getKey();
                final var curChildren = universalChildren.get(curUri);
                if (curChildren == null) {
                    continue;
                }
                for (final var childUri : curChildren) {
                    final var childMethodSig2Id =
                        definedType2Sig2Id.getOrDefault(childUri, new HashMap<>());
                    final var idInChild = childMethodSig2Id.get(curMethodSig);
                    if (idInChild == null) {
                        final var childParents = universalParents.get(childUri);
                        if (childParents == null) {
                            continue;
                        }
                        for (final var childsParent : childParents) {
                            final var childsParentMethods =
                                definedType2Sig2Id.getOrDefault(childsParent, new HashMap<>());
                            final var id = childsParentMethods.get(curMethodSig);
                            if (id != null) {
                                childMethodSig2Id.put(curMethodSig, id);
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

}
