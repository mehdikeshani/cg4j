package org.example;

import org.example.data.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;
import java.util.jar.JarFile;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class PackageSummaryTest {

    private PackageSummary expectedApplicationSummary;
    private PackageSummary extractedApplicationSummary;

    @BeforeEach
    public void setUp() throws IOException, URISyntaxException {
        readExpectedApplicationSummary();
        extractApplicationSummary();
    }

    private void extractApplicationSummary() throws IOException {
        var classLoader = getClass().getClassLoader();
        var appJarFile = classLoader.getResource("app-1.0-SNAPSHOT.jar");
        assert appJarFile != null;
        extractedApplicationSummary =  Main.toPckgSummary(new JarFile(appJarFile.getPath()), "app-1.0");
    }

    private void readExpectedApplicationSummary() throws IOException, URISyntaxException {
            final var file =
                    new File(Objects.requireNonNull(Thread.currentThread().getContextClassLoader()
                            .getResource("packageSummary.json")).toURI().getPath());
            var mapper = ObjectMapperFactory.createObjectMapper();
            expectedApplicationSummary = mapper.readValue(file, PackageSummary.class);
    }

    @Test
    public void testTypesFullNames() {
        Set<String> expectedFullNames = expectedApplicationSummary.types().stream()
                .map(Type::fullName)
                .collect(Collectors.toSet());

        for (var type : extractedApplicationSummary.types()) {
            assertTrue(expectedFullNames.contains(type.fullName()));
        }
    }

    @Test
    public void testTypesSuperClasses() {
        Set<String> expectedSuperClasses = expectedApplicationSummary.types().stream()
                .map(Type::superClass)
                .collect(Collectors.toSet());

        for (var type : extractedApplicationSummary.types()) {
            assertTrue(expectedSuperClasses.contains(type.superClass()));
        }
    }

    @Test
    public void testTypesSuperInterfaces() {
        Set<String> expectedSuperInterfaces = expectedApplicationSummary.types().stream()
                .flatMap(type -> Arrays.stream(type.superInterface()))
                .collect(Collectors.toSet());

        for (var type : extractedApplicationSummary.types()) {
                for (String superInterface : type.superInterface()) {
                    assertTrue(expectedSuperInterfaces.contains(superInterface),
                            "The set should contain '" + superInterface + "'");
                }
            }
        }

    @Test
    public void testImplementedMethodsFullName() {
        Set<String> expectedImplementedMethodsFullName = expectedApplicationSummary.types().stream()
                .flatMap(applicationSummary -> applicationSummary.implementedMethods().stream())
                .map(ImplementedMethod::name)
                .collect(Collectors.toSet());

        for (var type : extractedApplicationSummary.types()) {
            for (var implementedMethod : type.implementedMethods()) {
                assertTrue(expectedImplementedMethodsFullName.contains(implementedMethod.name()));
            }
        }
    }

    @Test
    public void testNumberofCallSites() {
        Set<List<CallSite>> expectedImplementedMethodsCallSites = expectedApplicationSummary.types().stream()
                .flatMap(applicationSummary -> applicationSummary.implementedMethods().stream())
                .map(ImplementedMethod::callSites)
                .collect(Collectors.toSet());

        for (var type : extractedApplicationSummary.types()) {
            for (var implementedMethod : type.implementedMethods()) {
                assertTrue(expectedImplementedMethodsCallSites.contains(implementedMethod.callSites()));
            }
        }
    }

    @Test
    public void testCallSiteLineNumber() {
        Map<String, Set<Integer>> expectedCallSiteLineNumber = expectedApplicationSummary.types().stream()
                .collect(Collectors.toMap(
                        Type::fullName,
                        entry -> entry.implementedMethods().stream()
                                .flatMap(method -> method.callSites().stream())
                                .map(CallSite::line)
                                .collect(Collectors.toSet())
                ));

        for (var type : extractedApplicationSummary.types()) {
            for (var implementedMethod : type.implementedMethods()) {
                for (var cs : implementedMethod.callSites()) {
                    assertTrue(expectedCallSiteLineNumber.get(type.fullName()).contains(cs.line()));
                }
            }
        }
    }

    @Test
    public void testInvokeInstructions() {
        Map<String, Map<String, Set<CallSite>>> expectedInvokeInstructions = expectedApplicationSummary.types().stream()
                .collect(Collectors.toMap(
                        Type::fullName,
                        entry -> entry.implementedMethods().stream()
                                .collect(Collectors.toMap(
                                        ImplementedMethod::name,
                                        method -> new HashSet<>(method.callSites())
                                ))
                ));

        for (var type : extractedApplicationSummary.types()) {
            for (var implementedMethod : type.implementedMethods()) {
                var lineNumber2InvokeIns = expectedInvokeInstructions.get(type.fullName()).get(implementedMethod.name()).stream()
                        .collect(Collectors.toMap(CallSite::line, CallSite::invocationInstruction));
                for (var cs : implementedMethod.callSites()) {
                    assertEquals(lineNumber2InvokeIns.get(cs.line()), cs.invocationInstruction());
                }
            }
        }
    }

    @Test
    public void testTargetSignatures() {
        Map<String, Map<String, Set<CallSite>>> expectedTargetSignatures = expectedApplicationSummary.types().stream()
                .collect(Collectors.toMap(
                        Type::fullName,
                        entry -> entry.implementedMethods().stream()
                                .collect(Collectors.toMap(
                                        ImplementedMethod::name,
                                        method -> new HashSet<>(method.callSites())
                                ))
                ));

        for (var type : extractedApplicationSummary.types()) {
            for (var implementedMethod : type.implementedMethods()) {
                var lineNumber2TargetSigs = expectedTargetSignatures.get(type.fullName()).get(implementedMethod.name()).stream()
                        .collect(Collectors.toMap(CallSite::line, CallSite::targetSignature));
                for (var cs : implementedMethod.callSites()) {
                    assertEquals(lineNumber2TargetSigs.get(cs.line()), cs.targetSignature());
                }
            }
        }
    }

    @Test
    public void testReceiverTypes() {
        Map<String, Map<String, Set<CallSite>>> expectedTargetSignatures = expectedApplicationSummary.types().stream()
                .collect(Collectors.toMap(
                        Type::fullName,
                        entry -> entry.implementedMethods().stream()
                                .collect(Collectors.toMap(
                                        ImplementedMethod::name,
                                        method -> new HashSet<>(method.callSites())
                                ))
                ));

        for (var type : extractedApplicationSummary.types()) {
            for (var implementedMethod : type.implementedMethods()) {
                var lineNumber2ReceiverTypes = expectedTargetSignatures.get(type.fullName()).get(implementedMethod.name()).stream()
                        .collect(Collectors.toMap(CallSite::line, CallSite::receiverType));
                for (var cs : implementedMethod.callSites()) {
                    assertEquals(lineNumber2ReceiverTypes.get(cs.line()), cs.receiverType());
                }
            }
        }
    }
}