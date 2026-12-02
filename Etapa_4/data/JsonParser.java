package data;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class JsonParser {
    private final String input;
    private int position;

    private JsonParser(String input) {
        this.input = input;
    }

    static Object parse(Path path) throws DataLoadException {
        final String contents;
        try {
            contents = Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadException("No se pudo leer el archivo " + path + ": "
                    + e.getMessage(), e);
        }
        return new JsonParser(contents).parseDocument(path);
    }

    private Object parseDocument(Path path) throws DataLoadException {
        skipWhitespace();
        Object value = parseValue(path);
        skipWhitespace();
        if (position != input.length()) {
            throw error(path, "contenido después del valor JSON");
        }
        return value;
    }

    private Object parseValue(Path path) throws DataLoadException {
        skipWhitespace();
        if (position >= input.length()) {
            throw error(path, "se esperaba un valor JSON");
        }

        char current = input.charAt(position);
        if (current == '{') {
            return parseObject(path);
        }
        if (current == '[') {
            return parseArray(path);
        }
        if (current == '"') {
            return parseString(path);
        }
        if (current == 't') {
            return parseLiteral(path, "true", Boolean.TRUE);
        }
        if (current == 'f') {
            return parseLiteral(path, "false", Boolean.FALSE);
        }
        if (current == 'n') {
            return parseLiteral(path, "null", null);
        }
        if (current == '-' || isDigit(current)) {
            return parseNumber(path);
        }
        throw error(path, "valor JSON inválido");
    }

    private Map<String, Object> parseObject(Path path) throws DataLoadException {
        position++;
        skipWhitespace();
        Map<String, Object> object = new LinkedHashMap<>();
        if (consume('}')) {
            return object;
        }

        while (true) {
            skipWhitespace();
            if (position >= input.length() || input.charAt(position) != '"') {
                throw error(path, "se esperaba una clave de objeto");
            }
            String key = parseString(path);
            skipWhitespace();
            if (!consume(':')) {
                throw error(path, "se esperaba ':' después de una clave");
            }
            Object value = parseValue(path);
            if (object.containsKey(key)) {
                throw error(path, "clave duplicada: " + key);
            }
            object.put(key, value);
            skipWhitespace();
            if (consume('}')) {
                return object;
            }
            if (!consume(',')) {
                throw error(path, "se esperaba ',' o '}'");
            }
        }
    }

    private List<Object> parseArray(Path path) throws DataLoadException {
        position++;
        skipWhitespace();
        List<Object> array = new ArrayList<>();
        if (consume(']')) {
            return array;
        }

        while (true) {
            array.add(parseValue(path));
            skipWhitespace();
            if (consume(']')) {
                return array;
            }
            if (!consume(',')) {
                throw error(path, "se esperaba ',' o ']'");
            }
        }
    }

    private String parseString(Path path) throws DataLoadException {
        position++;
        StringBuilder value = new StringBuilder();
        while (position < input.length()) {
            char current = input.charAt(position++);
            if (current == '"') {
                return value.toString();
            }
            if (current < 0x20) {
                throw error(path, "carácter de control sin escapar en texto");
            }
            if (current != '\\') {
                value.append(current);
                continue;
            }
            if (position >= input.length()) {
                throw error(path, "escape incompleto en texto");
            }
            char escaped = input.charAt(position++);
            switch (escaped) {
                case '"': value.append('"'); break;
                case '\\': value.append('\\'); break;
                case '/': value.append('/'); break;
                case 'b': value.append('\b'); break;
                case 'f': value.append('\f'); break;
                case 'n': value.append('\n'); break;
                case 'r': value.append('\r'); break;
                case 't': value.append('\t'); break;
                case 'u': value.append(parseUnicodeEscape(path)); break;
                default: throw error(path, "escape inválido en texto");
            }
        }
        throw error(path, "texto sin cerrar");
    }

    private char parseUnicodeEscape(Path path) throws DataLoadException {
        if (position + 4 > input.length()) {
            throw error(path, "escape Unicode incompleto");
        }
        int value = 0;
        for (int i = 0; i < 4; i++) {
            int digit = Character.digit(input.charAt(position++), 16);
            if (digit < 0) {
                throw error(path, "escape Unicode inválido");
            }
            value = value * 16 + digit;
        }
        return (char) value;
    }

    private BigDecimal parseNumber(Path path) throws DataLoadException {
        int start = position;
        consume('-');
        if (consume('0')) {
            if (position < input.length() && isDigit(input.charAt(position))) {
                throw error(path, "número con cero inicial");
            }
        } else if (!consumeDigits()) {
            throw error(path, "número inválido");
        }
        if (consume('.')) {
            if (!consumeDigits()) {
                throw error(path, "fracción sin dígitos");
            }
        }
        if (consume('e') || consume('E')) {
            if (!consume('+')) {
                consume('-');
            }
            if (!consumeDigits()) {
                throw error(path, "exponente sin dígitos");
            }
        }
        try {
            return new BigDecimal(input.substring(start, position));
        } catch (NumberFormatException e) {
            throw error(path, "número inválido");
        }
    }

    private boolean consumeDigits() {
        int start = position;
        while (position < input.length() && isDigit(input.charAt(position))) {
            position++;
        }
        return position > start;
    }

    private Object parseLiteral(Path path, String literal, Object value)
            throws DataLoadException {
        if (!input.startsWith(literal, position)) {
            throw error(path, "literal JSON inválido");
        }
        position += literal.length();
        return value;
    }

    private void skipWhitespace() {
        while (position < input.length()) {
            char current = input.charAt(position);
            if (current != ' ' && current != '\n' && current != '\r' && current != '\t') {
                return;
            }
            position++;
        }
    }

    private boolean consume(char expected) {
        if (position < input.length() && input.charAt(position) == expected) {
            position++;
            return true;
        }
        return false;
    }

    private static boolean isDigit(char value) {
        return value >= '0' && value <= '9';
    }

    private DataLoadException error(Path path, String message) {
        return new DataLoadException("JSON inválido en " + path + " (posición "
                + position + "): " + message);
    }
}
