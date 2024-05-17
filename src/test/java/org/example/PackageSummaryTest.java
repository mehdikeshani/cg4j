package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.data.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class PackageSummaryTest {

    private Map<String, PackageSummary> expectedApplicationSummary;
    private Map<String, PackageSummary> extractedApplicationSummary;

    @BeforeEach
    public void setUp() throws IOException {
        readExpectedApplicationSummary();
        extractApplicationSummary();
        System.out.println("...");
    }

    private void extractApplicationSummary() {
        var classLoader = getClass().getClassLoader();
        var appJarFile = classLoader.getResource("app-1.0-SNAPSHOT.jar");
        assert appJarFile != null;
        extractedApplicationSummary = ApplicationSummary.extract(appJarFile.getPath());
    }

    private void readExpectedApplicationSummary() throws IOException {
        var classLoader = getClass().getClassLoader();
        try (var inputStream = classLoader.getResourceAsStream("applicationSummary.json")) {
            if (inputStream == null) {
                throw new IllegalArgumentException("File not found!");
            }
            ObjectMapper mapper = new ObjectMapper();
            expectedApplicationSummary = mapper.readValue(inputStream, new TypeReference<Map<String, PackageSummary>>() {});
        }
    }

    @Test
    public void testTypesFullNames() {
        Set<String> expectedFullNames = expectedApplicationSummary.values().stream()
                .flatMap(applicationSummary -> applicationSummary.types().stream())
                .map(Type::fullName)
                .collect(Collectors.toSet());

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            var types = packageSummary.types();
            for (Type type : types) {
                assertTrue(expectedFullNames.contains(type.fullName()));
            }
        }
    }

    @Test
    public void testTypesSuperClasses() {
        Set<String> expectedSuperClasses = expectedApplicationSummary.values().stream()
                .flatMap(applicationSummary -> applicationSummary.types().stream())
                .map(Type::superClass)
                .collect(Collectors.toSet());

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            var types = packageSummary.types();
            for (Type type : types) {
                assertTrue(expectedSuperClasses.contains(type.superClass()));
            }
        }
    }

    @Test
    public void testTypesSuperInterfaces() {
        Set<String> expectedSuperInterfaces = expectedApplicationSummary.values().stream()
                .flatMap(applicationSummary -> applicationSummary.types().stream())
                .flatMap(type -> Arrays.stream(type.superInterface()))
                .collect(Collectors.toSet());

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            var types = packageSummary.types();
            for (Type type : types) {
                for (String superInterface : type.superInterface()) {
                    assertTrue(expectedSuperInterfaces.contains(superInterface),
                            "The set should contain '" + superInterface + "'");
                }
            }
        }
    }

    @Test
    public void testImplementedMethodsFullName() {
        Set<String> expectedImplementedMethodsFullName = expectedApplicationSummary.values().stream()
                .flatMap(applicationSummary -> applicationSummary.implementedMethods().stream())
                .map(ImplementedMethod::fullName)
                .collect(Collectors.toSet());

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            for (var implementedMethod : packageSummary.implementedMethods()) {
                assertTrue(expectedImplementedMethodsFullName.contains(implementedMethod.fullName()));
            }
        }
    }

    @Test
    public void testNumberofCallSites() {
        Set<List<CallSite>> expectedImplementedMethodsCallSites = expectedApplicationSummary.values().stream()
                .flatMap(applicationSummary -> applicationSummary.implementedMethods().stream())
                .map(ImplementedMethod::callSites)
                .collect(Collectors.toSet());

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            for (var implementedMethod : packageSummary.implementedMethods()) {
                assertTrue(expectedImplementedMethodsCallSites.contains(implementedMethod.callSites()));
            }
        }
    }

    @Test
    public void testCallSiteLineNumber() {
        Map<String, Set<Integer>> expectedCallSiteLineNumber = expectedApplicationSummary.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().implementedMethods().stream()
                                .flatMap(method -> method.callSites().stream())
                                .map(CallSite::line)
                                .collect(Collectors.toSet())
                ));

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            for (var implementedMethod : packageSummary.implementedMethods()) {
                for (var cs : implementedMethod.callSites()) {
                    assertTrue(expectedCallSiteLineNumber.get(entry.getKey()).contains(cs.line()));
                }
            }
        }
    }

    @Test
    public void testInvokeInstructions() {
        Map<String, Map<String, Set<CallSite>>> expectedInvokeInstructions = expectedApplicationSummary.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().implementedMethods().stream()
                                .collect(Collectors.toMap(
                                        ImplementedMethod::fullName,
                                        method -> new HashSet<>(method.callSites())
                                ))
                ));

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            for (var implementedMethod : packageSummary.implementedMethods()) {
                   var lineNumber2InvokeIns = expectedInvokeInstructions.get(entry.getKey()).get(implementedMethod.fullName()).stream()
                        .collect(Collectors.toMap(CallSite::line, CallSite::invocationInstruction));
                for (var cs : implementedMethod.callSites()) {
                    assertEquals(lineNumber2InvokeIns.get(cs.line()), cs.invocationInstruction());
                }
            }
        }
    }

    @Test
    public void testTargetSignatures() {
        Map<String, Map<String, Set<CallSite>>> expectedTargetSignatures = expectedApplicationSummary.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().implementedMethods().stream()
                                .collect(Collectors.toMap(
                                        ImplementedMethod::fullName,
                                        method -> new HashSet<>(method.callSites())
                                ))
                ));

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            for (var implementedMethod : packageSummary.implementedMethods()) {
                var lineNumber2TargetSigs = expectedTargetSignatures.get(entry.getKey()).get(implementedMethod.fullName()).stream()
                        .collect(Collectors.toMap(CallSite::line, CallSite::targetSignature));
                for (var cs : implementedMethod.callSites()) {
                    assertEquals(lineNumber2TargetSigs.get(cs.line()), cs.targetSignature());
                }
            }
        }
    }

    @Test
    public void testReceiverTypes() {
        Map<String, Map<String, Set<CallSite>>> expectedTargetSignatures = expectedApplicationSummary.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().implementedMethods().stream()
                                .collect(Collectors.toMap(
                                        ImplementedMethod::fullName,
                                        method -> new HashSet<>(method.callSites())
                                ))
                ));

        for (var entry : extractedApplicationSummary.entrySet()) {
            var packageSummary = entry.getValue();
            for (var implementedMethod : packageSummary.implementedMethods()) {
                var lineNumber2ReceiverTypes = expectedTargetSignatures.get(entry.getKey()).get(implementedMethod.fullName()).stream()
                        .collect(Collectors.toMap(CallSite::line, CallSite::receiverType));
                for (var cs : implementedMethod.callSites()) {
                    assertEquals(lineNumber2ReceiverTypes.get(cs.line()), cs.receiverType());
                }
            }
        }
    }
}