package org.example.data;

import com.google.common.collect.BiMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record UniversalClassHierarchy(Map<String, List<String>> universalParents,
                                      Map<String, Set<String>> universalChildren,
                                      Map<String, Map<String, Long>> type2Sig2Id,
                                      BiMap<Long, ImplementedMethod> id2Method) {
}
