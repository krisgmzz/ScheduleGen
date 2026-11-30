package data;

// Error al cargar o unir los archivos de entrada (archivo faltante, JSON inválido, grupo inexistente...).
public class DataLoadException extends Exception {
    private static final long serialVersionUID = 1L;

    public DataLoadException(String message) { super(message); }
    public DataLoadException(String message, Throwable cause) { super(message, cause); }
}
