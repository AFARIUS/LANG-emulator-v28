import org.antlr.v4.runtime.*;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import parser.ConfigLangLexer;
import parser.ConfigLangParser;
import visitor.EvalVisitor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Главный класс приложения.
 */
public class Main {
    private static final int EXIT_ERROR = 1;
    private static final int EXPECTED_ARGS = 2;
    private static final int YAML_INDENT = 2;

    /**
     * Точка входа.
     * @param args аргументы: input_file, output_file
     */
    public static void main(String[] args) {
        if (args.length != EXPECTED_ARGS) {
            System.err.println("Usage: java -jar app.jar <input> <output>");
            System.exit(EXIT_ERROR);
            return;
        }

        try {
            String content = Files.readString(Path.of(args[0]));
            Map<String, Object> result = processContent(content);
            writeYaml(result, Path.of(args[1]));
        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
            System.exit(EXIT_ERROR);
        } catch (RuntimeException e) {
            System.err.println("Syntax error: " + e.getMessage());
            System.exit(EXIT_ERROR);
        }
    }

    private static Map<String, Object> processContent(String content) {
        ConfigLangLexer lexer = new ConfigLangLexer(CharStreams.fromString(content));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        ConfigLangParser parser = new ConfigLangParser(tokens);

        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer,
                                    Object offendingSymbol, int line,
                                    int charPositionInLine, String msg,
                                    RecognitionException e) {
                throw new RuntimeException("line " + line + ":" + charPositionInLine + " " + msg);
            }
        });

        ConfigLangParser.ProgramContext tree = parser.program();
        EvalVisitor visitor = new EvalVisitor();
        return visitor.visitProgram(tree);
    }

    private static void writeYaml(Map<String, Object> result, Path path) throws IOException {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setIndent(YAML_INDENT);

        Yaml yaml = new Yaml(options);
        Files.writeString(path, yaml.dump(result));
        System.out.println("Successfully processed: " + path);
    }
}