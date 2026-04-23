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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.finos.legend.engine.language.pure.grammar.from.PureGrammarParser;
import org.finos.legend.engine.protocol.pure.v1.model.context.PureModelContextData;
import org.finos.legend.engine.shared.core.ObjectMapperFactory;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestPmcdCompileCli
{
    private final ObjectMapper objectMapper = ObjectMapperFactory.getNewStandardObjectMapperWithPureProtocolExtensionSupports();

    @Test
    public void testCompilePmcdFromStdin() throws Exception
    {
        ExecutionResult result = execute(new String[]{ "--pmcd", "-", "--pretty" }, toPmcdJson(
                "Class test::Person\n" +
                        "{\n" +
                        "  name: String[1];\n" +
                        "}\n"
        ));

        Assert.assertEquals(PmcdCompileCli.EXIT_SUCCESS, result.exitCode);
        Assert.assertEquals("OK", result.report.get("message").asText());
        Assert.assertFalse(result.report.get("hasErrors").asBoolean());
        Assert.assertFalse(result.report.get("hasWarnings").asBoolean());
        Assert.assertEquals(0, result.report.get("errors").size());
        Assert.assertEquals(0, result.report.get("warnings").size());
        Assert.assertTrue(result.stdout.contains(System.lineSeparator()));
    }

    @Test
    public void testCompilePmcdWithWarnings() throws Exception
    {
        ExecutionResult result = execute(new String[]{ "--pmcd", "-" }, toPmcdJson(
                "Class test::A\n" +
                        "{\n" +
                        "   property : Integer[0..1];\n" +
                        "   property : String[1];\n" +
                        "   other : String[1];\n" +
                        "   ok : String[1];\n" +
                        "   other: String[1];\n" +
                        "}\n"
        ));

        Assert.assertEquals(PmcdCompileCli.EXIT_SUCCESS, result.exitCode);
        Assert.assertEquals("OK", result.report.get("message").asText());
        Assert.assertFalse(result.report.get("hasErrors").asBoolean());
        Assert.assertTrue(result.report.get("hasWarnings").asBoolean());
        Assert.assertEquals(2, result.report.get("warnings").size());
        Assert.assertTrue(result.report.get("warnings").get(0).get("prettyMessage").asText().contains("COMPILATION warning"));
    }

    @Test
    public void testCompilePmcdWithErrorsFromFile() throws Exception
    {
        Path pmcdFile = Files.createTempFile("pmcd-compile-cli", ".json");
        try
        {
            Files.write(pmcdFile, toPmcdJson(
                    "Class anything::class {}\n" +
                            "###Mapping\n" +
                            "Mapping anything::somethingelse ()\n" +
                            "###Pure\n" +
                            "Class anything::somethingelse\n" +
                            "{\n" +
                            "}\n"
            ).getBytes(StandardCharsets.UTF_8));

            ExecutionResult result = execute(new String[]{ "--pmcd", pmcdFile.toString() }, "");

            Assert.assertEquals(PmcdCompileCli.EXIT_COMPILE_ERRORS, result.exitCode);
            Assert.assertEquals("FAILED", result.report.get("message").asText());
            Assert.assertTrue(result.report.get("hasErrors").asBoolean());
            Assert.assertEquals(1, result.report.get("errors").size());
            Assert.assertTrue(result.report.get("errors").get(0).get("prettyMessage").asText().contains("Duplicated element 'anything::somethingelse'"));
        }
        finally
        {
            Files.deleteIfExists(pmcdFile);
        }
    }

    @Test
    public void testMalformedPmcdInput() throws Exception
    {
        ExecutionResult result = execute(new String[]{ "--pmcd", "-" }, "{not valid json");

        Assert.assertEquals(PmcdCompileCli.EXIT_USAGE_OR_INPUT_ERROR, result.exitCode);
        Assert.assertEquals("FAILED", result.report.get("message").asText());
        Assert.assertTrue(result.report.get("hasErrors").asBoolean());
        Assert.assertEquals("DESERIALIZATION", result.report.get("errors").get(0).get("type").asText());
    }

    private ExecutionResult execute(String[] args, String stdin) throws Exception
    {
        PmcdCompileCli cli = new PmcdCompileCli();
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        int exitCode = cli.run(
                args,
                new ByteArrayInputStream(stdin.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(stdout, true, StandardCharsets.UTF_8.name()),
                new PrintStream(stderr, true, StandardCharsets.UTF_8.name())
        );
        String stdoutText = stdout.toString(StandardCharsets.UTF_8.name());
        String stderrText = stderr.toString(StandardCharsets.UTF_8.name());
        return new ExecutionResult(exitCode, stdoutText, stderrText, this.objectMapper.readTree(stdoutText));
    }

    private String toPmcdJson(String grammar) throws Exception
    {
        PureModelContextData pureModelContextData = PureGrammarParser.newInstance().parseModel(grammar);
        return this.objectMapper.writeValueAsString(pureModelContextData);
    }

    private static class ExecutionResult
    {
        private final int exitCode;
        private final String stdout;
        private final String stderr;
        private final JsonNode report;

        private ExecutionResult(int exitCode, String stdout, String stderr, JsonNode report)
        {
            this.exitCode = exitCode;
            this.stdout = stdout;
            this.stderr = stderr;
            this.report = report;
        }
    }
}
