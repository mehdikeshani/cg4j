package org.example;



import picocli.CommandLine;

public class Main implements Runnable {

    @CommandLine.Option(names = {"-j", "--inputJarFile"}, description = "Input JAR file to be analyzed")
    String inputJarFile;

    public static void main(String[] args) {
        System.exit(new CommandLine(new Main()).execute(args));
    }

    @Override
    public void run() {
        ApplicationSummary.extract(inputJarFile);
    }
}