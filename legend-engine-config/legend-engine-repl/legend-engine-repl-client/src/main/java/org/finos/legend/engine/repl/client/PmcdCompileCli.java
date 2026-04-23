// Copyright 2026 Goldman Sachs
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package org.finos.legend.engine.repl.client;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.finos.legend.engine.language.pure.compiler.Compiler;
import org.finos.legend.engine.language.pure.compiler.toPureGraph.PureModel;
import org.finos.legend.engine.language.pure.compiler.toPureGraph.PureModelProcessParameter;
import org.finos.legend.engine.language.pure.compiler.toPureGraph.defect.Defect;
import org.finos.legend.engine.protocol.pure.m3.SourceInformation;
import org.finos.legend.engine.protocol.pure.v1.model.context.PureModelContextData;
import org.finos.legend.engine.shared.core.ObjectMapperFactory;
import org.finos.legend.engine.shared.core.deployment.DeploymentMode;
import org.finos.legend.engine.shared.core.identity.Identity;
import org.finos.legend.engine.shared.core.operational.errorManagement.EngineException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

public class PmcdCompileCli
{
    static final int EXIT_SUCCESS = 0;
    static final int EXIT_COMPILE_ERRORS = 1;
    static final int EXIT_USAGE_OR_INPUT_ERROR = 2;

    private static final String STDIN_PATH = "-";
    private static final String ARG_PMCD = "--pmcd";
    private static final String ARG_PRETTY = "--pretty";
    private static final String ARG_HELP = "--help";

    private final ObjectMapper objectMapper = ObjectMapperFactory.getNewStandardObjectMapperWithPureProtocolExtensionSupports();
    private final ForkJoinPool forkJoinPool = new ForkJoinPool(Runtime.getRuntime().availableProcessors());

    public static void main(String[] args)
    {
        PmcdCompileCli cli = new PmcdCompileCli();
        int exitCode = cli.run(args, System.in, System.out, System.err);
        if (exitCode != EXIT_SUCCESS)
        {
            System.exit(exitCode);
        }
    }

    int run(String[] args, InputStream stdin, PrintStream stdout, PrintStream stderr)
    {
        CliArguments cliArguments;
        try
        {
            cliArguments = CliArguments.parse(args);
        }
        catch (IllegalArgumentException e)
        {
            stderr.println(e.getMessage());
            printUsage(stderr);
            return EXIT_USAGE_OR_INPUT_ERROR;
        }

        if (cliArguments.help)
        {
            printUsage(stdout);
            return EXIT_SUCCESS;
        }

        CompileReport report;
        int exitCode;
        try
        {
            byte[] inputBytes = readInput(cliArguments.pmcdPath, stdin);
            report = compilePmcd(inputBytes);
            exitCode = isUsageOrInputFailure(report) ? EXIT_USAGE_OR_INPUT_ERROR : (report.hasErrors ? EXIT_COMPILE_ERRORS : EXIT_SUCCESS);
        }
        catch (IOException e)
        {
            report = CompileReport.failure(diagnostic("IO", e.getMessage(), null, null, null));
            exitCode = EXIT_USAGE_OR_INPUT_ERROR;
        }
        catch (Exception e)
        {
            report = CompileReport.failure(toDiagnostic(e));
            exitCode = EXIT_USAGE_OR_INPUT_ERROR;
        }

        writeReport(report, stdout, cliArguments.pretty);
        return exitCode;
    }

    private static boolean isUsageOrInputFailure(CompileReport report)
    {
        return report.hasErrors
                && report.errors.size() == 1
                && ("DESERIALIZATION".equals(report.errors.get(0).type) || "INPUT".equals(report.errors.get(0).type) || "IO".equals(report.errors.get(0).type));
    }

    CompileReport compilePmcd(byte[] inputBytes)
    {
        try
        {
            PureModelContextData pureModelContextData = this.objectMapper.readValue(inputBytes, PureModelContextData.class);
            PureModelProcessParameter processParameter = PureModelProcessParameter.newBuilder()
                    .withForkJoinPool(this.forkJoinPool)
                    .withEnablePartialCompilation(true)
                    .build();
            PureModel pureModel = Compiler.compile(pureModelContextData, DeploymentMode.PROD, Identity.getAnonymousIdentity().getName(), null, processParameter);
            pureModelContextData.getElements().forEach(pureModel::getPackageableElement);

            List<Diagnostic> errors = pureModel.getEngineExceptions().stream()
                    .map(PmcdCompileCli::toDiagnostic)
                    .collect(Collectors.toList());
            List<Diagnostic> warnings = pureModel.getDefects().stream()
                    .map(PmcdCompileCli::toDiagnostic)
                    .collect(Collectors.toList());
            return CompileReport.of(errors, warnings);
        }
        catch (Exception e)
        {
            EngineException engineException = EngineException.findException(e);
            if (engineException != null)
            {
                return CompileReport.failure(toDiagnostic(engineException));
            }
            return CompileReport.failure(diagnostic("DESERIALIZATION", e.getMessage(), null, null, null));
        }
    }

    private static byte[] readInput(String pmcdPath, InputStream stdin) throws IOException
    {
        if (STDIN_PATH.equals(pmcdPath))
        {
            return readAllBytes(stdin);
        }
        return Files.readAllBytes(Paths.get(pmcdPath));
    }

    private static byte[] readAllBytes(InputStream inputStream) throws IOException
    {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int read;
        while ((read = inputStream.read(data)) != -1)
        {
            buffer.write(data, 0, read);
        }
        return buffer.toByteArray();
    }

    private void writeReport(CompileReport report, PrintStream stdout, boolean pretty)
    {
        try
        {
            String json = pretty ? this.objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(report) : this.objectMapper.writeValueAsString(report);
            stdout.println(json);
        }
        catch (Exception e)
        {
            throw new RuntimeException("Failed to serialize compile report", e);
        }
    }

    private static Diagnostic toDiagnostic(EngineException engineException)
    {
        return diagnostic(
                engineException.getErrorType() == null ? "COMPILATION" : engineException.getErrorType().name(),
                engineException.getMessage(),
                engineException.toPretty(),
                engineException.getSourceInformation(),
                "error"
        );
    }

    private static Diagnostic toDiagnostic(Defect defect)
    {
        return diagnostic(
                defect.defectTypeId,
                defect.message,
                defect.buildPrettyDefectMessage(),
                defect.sourceInformation,
                defect.defectSeverityLevel == null ? null : defect.defectSeverityLevel.level
        );
    }

    private static Diagnostic toDiagnostic(Exception exception)
    {
        EngineException engineException = EngineException.findException(exception);
        return engineException == null ? diagnostic("INPUT", exception.getMessage(), null, null, null) : toDiagnostic(engineException);
    }

    private static Diagnostic diagnostic(String type, String message, String prettyMessage, SourceInformation sourceInformation, String severity)
    {
        Diagnostic diagnostic = new Diagnostic();
        diagnostic.type = type;
        diagnostic.message = message;
        diagnostic.prettyMessage = prettyMessage;
        diagnostic.sourceInformation = sourceInformation;
        diagnostic.severity = severity;
        return diagnostic;
    }

    private static void printUsage(PrintStream stream)
    {
        stream.println("Usage: pmcd-compile --pmcd <path|-> [--pretty]");
        stream.println("  --pmcd <path>  Read PMCD JSON from a file");
        stream.println("  --pmcd -       Read PMCD JSON from stdin");
        stream.println("  --pretty       Pretty-print the JSON diagnostics");
        stream.println("  --help         Show this message");
    }

    private static class CliArguments
    {
        private final boolean help;
        private final String pmcdPath;
        private final boolean pretty;

        private CliArguments(boolean help, String pmcdPath, boolean pretty)
        {
            this.help = help;
            this.pmcdPath = pmcdPath;
            this.pretty = pretty;
        }

        private static CliArguments parse(String[] args)
        {
            boolean help = false;
            boolean pretty = false;
            String pmcdPath = null;

            for (int i = 0; i < args.length; i++)
            {
                String arg = args[i];
                switch (arg)
                {
                    case ARG_HELP:
                        help = true;
                        break;
                    case ARG_PRETTY:
                        pretty = true;
                        break;
                    case ARG_PMCD:
                        if (i + 1 >= args.length)
                        {
                            throw new IllegalArgumentException("Missing value for " + ARG_PMCD);
                        }
                        pmcdPath = args[++i];
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown argument: " + arg);
                }
            }

            if (!help && pmcdPath == null)
            {
                throw new IllegalArgumentException("Missing required argument " + ARG_PMCD);
            }
            return new CliArguments(help, pmcdPath, pretty);
        }
    }

    @JsonPropertyOrder({"message", "hasErrors", "hasWarnings", "errors", "warnings"})
    public static class CompileReport
    {
        public String message;
        public boolean hasErrors;
        public boolean hasWarnings;
        public List<Diagnostic> errors;
        public List<Diagnostic> warnings;

        private static CompileReport of(List<Diagnostic> errors, List<Diagnostic> warnings)
        {
            CompileReport report = new CompileReport();
            report.message = errors.isEmpty() ? "OK" : "FAILED";
            report.hasErrors = !errors.isEmpty();
            report.hasWarnings = !warnings.isEmpty();
            report.errors = errors;
            report.warnings = warnings;
            return report;
        }

        private static CompileReport failure(Diagnostic error)
        {
            return of(Collections.singletonList(error), Collections.<Diagnostic>emptyList());
        }
    }

    @JsonPropertyOrder({"type", "severity", "message", "prettyMessage", "sourceInformation"})
    public static class Diagnostic
    {
        public String type;
        public String severity;
        public String message;
        public String prettyMessage;
        public SourceInformation sourceInformation;
    }
}
