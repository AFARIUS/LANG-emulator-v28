package visitor;

import parser.ConfigLangBaseVisitor;
import parser.ConfigLangParser;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Посетитель дерева разбора для вычисления констант и построения структур.
 */
public class EvalVisitor extends ConfigLangBaseVisitor<Object> {
    private final Map<String, Object> constants = new HashMap<>();

    /**
     * Обрабатывает всю программу.
     * @param ctx контекст
     * @return корневой словарь
     */
    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> visitProgram(ConfigLangParser.ProgramContext ctx) {
        for (ConfigLangParser.StatementContext stmt : ctx.statement()) {
            if (stmt.assignment() != null) {
                visit(stmt.assignment());
            }
        }

        for (int i = ctx.statement().size() - 1; i >= 0; i--) {
            if (ctx.statement(i).dict() != null) {
                return (Map<String, Object>) visit(ctx.statement(i).dict());
            }
        }
        return new LinkedHashMap<>();
    }

    /**
     * Обрабатывает объявление константы.
     * @param ctx контекст
     * @return null
     */
    @Override
    public Object visitAssignment(ConfigLangParser.AssignmentContext ctx) {
        constants.put(ctx.ID().getText(), visit(ctx.value()));
        return null;
    }

    /**
     * Обрабатывает вычисление константы #[имя].
     * @param ctx контекст
     * @return значение
     */
    @Override
    public Object visitEvalValue(ConfigLangParser.EvalValueContext ctx) {
        String name = ctx.eval().ID().getText();
        if (!constants.containsKey(name)) {
            throw new RuntimeException("Undefined constant: " + name);
        }
        return constants.get(name);
    }

    /**
     * Обрабатывает словарь.
     * @param ctx контекст
     * @return Map
     */
    @Override
    public Object visitDictValue(ConfigLangParser.DictValueContext ctx) {
        return visit(ctx.dict());
    }

    /**
     * Обрабатывает строку.
     * @param ctx контекст
     * @return строка без кавычек
     */
    @Override
    public Object visitStringValue(ConfigLangParser.StringValueContext ctx) {
        String text = ctx.STRING().getText();
        return text.substring(1, text.length() - 1);
    }

    /**
     * Обрабатывает число.
     * @param ctx контекст
     * @return Long или Double
     */
    @Override
    public Object visitNumberValue(ConfigLangParser.NumberValueContext ctx) {
        String text = ctx.NUMBER().getText();
        if (text.contains(".") || text.contains("e") || text.contains("E")) {
            return Double.parseDouble(text);
        }
        return Long.parseLong(text);
    }

    /**
     * Обрабатывает пары ключ-значение внутри словаря.
     * @param ctx контекст
     * @return Map
     */
    @Override
    public Object visitDict(ConfigLangParser.DictContext ctx) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (ctx.pair() != null) {
            for (ConfigLangParser.PairContext pair : ctx.pair()) {
                map.put(pair.ID().getText(), visit(pair.value()));
            }
        }
        return map;
    }
}