package org.example;

import it.unimi.dsi.fastutil.longs.LongLongPair;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.example.data.CallSite;
import org.example.data.ImplementedMethod;
import org.example.data.PackageSummary;
import org.example.data.UniversalClassHierarchy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CGGenerator {
    private final UniversalClassHierarchy universalClassHierarchy;
    private final List<PackageSummary> dependencySet;

    private static final Logger logger = LoggerFactory.getLogger(CGGenerator.class);

    public UniversalClassHierarchy getUniversalClassHierarchy() {
        return universalClassHierarchy;
    }

    public CGGenerator(UniversalClassHierarchy universalClassHierarchy,
                       List<PackageSummary> packageSummaries) {
        this.universalClassHierarchy = universalClassHierarchy;
        this.dependencySet = packageSummaries;
    }

    public static CGGenerator createCGGenerator(List<PackageSummary> dependencySet) {
        var universalClassHierarchy = ClassHierarchyCreator.createClassHierarchy(dependencySet);
        return new CGGenerator(universalClassHierarchy, dependencySet);
    }

    public Set<LongLongPair> mergeAllDeps() {
        final Set<LongLongPair> result = new HashSet<>();
        for (final var dep : this.dependencySet) {
            for (final var type : dep.types()) {
                var merged = mergeWithCHA(type.implementedMethods());
                result.addAll(merged);
            }
        }
        return result;
    }

    public Set<LongLongPair> mergeWithCHA(final List<ImplementedMethod> implementedMethods) {

        if (implementedMethods == null) {
            logger.error("Graph metadata is not available, cannot merge");
            return null;
        }

        final Set<LongLongPair> result = ConcurrentHashMap.newKeySet();

        implementedMethods.forEach(sourceMethod -> {

            for (var callSite : sourceMethod.callSites()) {
                resolve(result,
                    this.universalClassHierarchy.id2Method().inverse().get(sourceMethod), callSite);
            }
        });

        return result;
    }

    private void resolve(Set<LongLongPair> result, long sourceId, CallSite callSite) {
        final Set<String> emptySet = new HashSet<>();
        Map<String, Map<String, Long>> definedType2Sig2Id =
            this.universalClassHierarchy.type2Sig2Id();
        Map<String, Set<String>> universalChildren =
            this.universalClassHierarchy.universalChildren();

        final var targetSignature = callSite.targetSignature();

        // merge
        var targets = new LongOpenHashSet();
        var receiverTypeUri = callSite.receiverType();
        switch (callSite.invocationInstruction()) {
            case VIRTUAL, INTERFACE -> {
                final var children = universalChildren.getOrDefault(receiverTypeUri, emptySet);
                children.add(receiverTypeUri);
                for (final var child : children) {
                    final var childMethods = definedType2Sig2Id.get(child);
                    if (childMethods != null) {
                        final var target = childMethods.get(targetSignature);
                        if (target != null) {
                            targets.add(target.longValue());
                        }
                    }
                }
            }
            default -> {
                final var receiverMethods = definedType2Sig2Id.get(receiverTypeUri);
                if (receiverMethods != null) {
                    final var target = receiverMethods.get(targetSignature);
                    if (target != null) {
                        targets.add(target.longValue());
                    }
                }
            }
        }
        for (final var target : targets) {
            result.add(LongLongPair.of(sourceId, target));
        }
    }


}
