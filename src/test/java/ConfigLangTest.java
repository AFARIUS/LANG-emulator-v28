import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;
import parser.ConfigLangLexer;
import parser.ConfigLangParser;
import visitor.EvalVisitor;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigLangTest {

    private Map<String, Object> parseAndEval(String input) {
        ConfigLangLexer lexer = new ConfigLangLexer(CharStreams.fromString(input));
        ConfigLangParser parser = new ConfigLangParser(new CommonTokenStream(lexer));
        EvalVisitor visitor = new EvalVisitor();
        return visitor.visitProgram(parser.program());
    }

    @Test
    void testConstantsAndEvaluation() {
        String input = "10 -> x;\n{ value: #[x]; }";
        Map<String, Object> result = parseAndEval(input);
        assertEquals(10L, result.get("value"));
    }

    @Test
    void testNumbersAndStrings() {
        String input = "{ \n  int: -42;\n  float: 3.14;\n  exp: 1e-5;\n  str: 'Hello';\n}";
        Map<String, Object> result = parseAndEval(input);
        assertEquals(-42L, result.get("int"));
        assertEquals(3.14, result.get("float"));
        assertEquals(1e-5, result.get("exp"));
        assertEquals("Hello", result.get("str"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testNestedDictionaries() {
        String input = "{ \n  db: { host: 'localhost'; port: 5432; };\n  app: { name: 'test'; };\n}";
        Map<String, Object> result = parseAndEval(input);
        Map<String, Object> db = (Map<String, Object>) result.get("db");
        assertEquals("localhost", db.get("host"));
        assertEquals(5432L, db.get("port"));
    }
}