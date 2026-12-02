package data;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Combination;
import model.Course;
import model.Group;
import model.RejectedCombination;
import model.Selection;
import model.TimeBlock;
import model.ValidCombination;

// Adapter que convierte los resultados de Prolog (JSON) en combinaciones (objetos Java) y las une con el catálogo (JSON). Implementa CombinationRepository para que la interfaz no dependa de los JSON ni de Prolog.

public class PrologJsonAdapter implements CombinationRepository {
    private final Path prologResult;
    private final Path catalog;

    public PrologJsonAdapter(Path prologResult, Path catalog) {
        this.prologResult = prologResult;
        this.catalog = catalog;
    }

    @Override
    public List<Combination> loadCombinations() throws DataLoadException {
        Map<String, Object> resultDocument = object(JsonParser.parse(prologResult),
                "documento de resultados");
        int version = integer(required(resultDocument, "version", "resultados"),
                "resultados.version");
        if (version != 1) {
            throw new DataLoadException("Versión de resultados Prolog no soportada: "
                    + version + " (se esperaba 1)");
        }

        Map<String, Object> catalogDocument = object(JsonParser.parse(catalog),
                "documento del catálogo");
        Map<String, CatalogCourse> coursesByCode = readCatalog(catalogDocument);
        List<Object> results = array(required(resultDocument, "resultados", "resultados"),
                "resultados.resultados");
        List<Combination> combinations = new ArrayList<>(results.size());
        Set<Integer> ids = new HashSet<>();

        for (int i = 0; i < results.size(); i++) {
            String context = "resultados[" + i + "]";
            Map<String, Object> result = object(results.get(i), context);
            int id = integer(required(result, "id", context), context + ".id");
            if (id < 1 || !ids.add(id)) {
                throw new DataLoadException(context + ".id debe ser positivo y único: " + id);
            }

            List<Selection> selections = readSelections(result, coursesByCode, context);
            int totalCredits = integer(required(result, "creditos_totales", context),
                    context + ".creditos_totales");
            if (totalCredits < 0) {
                throw new DataLoadException(context + ".creditos_totales no puede ser negativo");
            }
            long selectionCredits = selections.stream().mapToLong(Selection::getCredits).sum();
            if (selectionCredits != totalCredits) {
                throw new DataLoadException(context + ".creditos_totales es " + totalCredits
                        + ", pero las selecciones suman " + selectionCredits);
            }

            Object validValue = required(result, "cumple", context);
            if (!(validValue instanceof Boolean)) {
                throw new DataLoadException(context + ".cumple debe ser booleano");
            }
            Object reason = required(result, "razon", context);
            if ((Boolean) validValue) {
                if (reason != null) {
                    throw new DataLoadException(context
                            + ".razon debe ser null para una combinación válida");
                }
                combinations.add(new ValidCombination(id, selections, totalCredits));
            } else {
                if (!(reason instanceof String) || ((String) reason).isBlank()) {
                    throw new DataLoadException(context
                            + ".razon debe ser texto para una combinación rechazada");
                }
                combinations.add(new RejectedCombination(id, selections, totalCredits,
                        (String) reason));
            }
        }
        return List.copyOf(combinations);
    }

    private Map<String, CatalogCourse> readCatalog(Map<String, Object> document)
            throws DataLoadException {
        List<Object> courses = array(required(document, "cursos", "catálogo"),
                "catálogo.cursos");
        Map<String, CatalogCourse> coursesByCode = new LinkedHashMap<>();
        for (int i = 0; i < courses.size(); i++) {
            String context = "catálogo.cursos[" + i + "]";
            Map<String, Object> source = object(courses.get(i), context);
            String code = text(required(source, "codigo", context), context + ".codigo");
            String name = string(required(source, "nombre", context), context + ".nombre");
            int credits = integer(required(source, "creditos", context), context + ".creditos");
            String career = text(required(source, "carrera", context), context + ".carrera");
            String area = text(required(source, "area", context), context + ".area");
            if (credits < 0) {
                throw new DataLoadException(context + ".creditos no puede ser negativo");
            }

            Course course = new Course(code, name, credits, career, area);
            List<Object> groups = array(required(source, "grupos", context), context + ".grupos");
            Map<Integer, Group> groupsByNumber = new HashMap<>();
            for (int j = 0; j < groups.size(); j++) {
                String groupContext = context + ".grupos[" + j + "]";
                Map<String, Object> groupSource = object(groups.get(j), groupContext);
                int number = integer(required(groupSource, "numero", groupContext),
                        groupContext + ".numero");
                if (number < 0 || groupsByNumber.containsKey(number)) {
                    throw new DataLoadException(groupContext
                            + ".numero debe ser no negativo y único: " + number);
                }

                List<Object> schedules = array(required(groupSource, "horarios", groupContext),
                        groupContext + ".horarios");
                List<TimeBlock> blocks = new ArrayList<>(schedules.size());
                for (int k = 0; k < schedules.size(); k++) {
                    String scheduleContext = groupContext + ".horarios[" + k + "]";
                    Map<String, Object> schedule = object(schedules.get(k), scheduleContext);
                    int day = integer(required(schedule, "dia", scheduleContext),
                            scheduleContext + ".dia");
                    int start = integer(required(schedule, "inicio", scheduleContext),
                            scheduleContext + ".inicio");
                    int end = integer(required(schedule, "fin", scheduleContext),
                            scheduleContext + ".fin");
                    try {
                        blocks.add(new TimeBlock(day, start, end));
                    } catch (IllegalArgumentException e) {
                        throw new DataLoadException(scheduleContext + ": " + e.getMessage(), e);
                    }
                }
                groupsByNumber.put(number, new Group(number, blocks));
            }
            if (coursesByCode.putIfAbsent(code,
                    new CatalogCourse(course, groupsByNumber)) != null) {
                throw new DataLoadException("Código de curso duplicado en el catálogo: " + code);
            }
        }
        return coursesByCode;
    }

    private List<Selection> readSelections(Map<String, Object> result,
            Map<String, CatalogCourse> coursesByCode, String context) throws DataLoadException {
        List<Object> sourceSelections = array(required(result, "selecciones", context),
                context + ".selecciones");
        List<Selection> selections = new ArrayList<>(sourceSelections.size());
        for (int i = 0; i < sourceSelections.size(); i++) {
            String selectionContext = context + ".selecciones[" + i + "]";
            Map<String, Object> source = object(sourceSelections.get(i), selectionContext);
            String code = text(required(source, "curso", selectionContext),
                    selectionContext + ".curso");
            int groupNumber = integer(required(source, "grupo", selectionContext),
                    selectionContext + ".grupo");
            CatalogCourse catalogCourse = coursesByCode.get(code);
            if (catalogCourse == null) {
                throw new DataLoadException(selectionContext
                        + ": el curso " + code + " no existe en el catálogo");
            }
            Group group = catalogCourse.groups.get(groupNumber);
            if (group == null) {
                throw new DataLoadException(selectionContext + ": el curso " + code
                        + " no tiene el grupo " + groupNumber + " en el catálogo");
            }

            int credits = integer(required(source, "creditos", selectionContext),
                    selectionContext + ".creditos");
            String career = text(required(source, "carrera", selectionContext),
                    selectionContext + ".carrera");
            String area = text(required(source, "area", selectionContext),
                    selectionContext + ".area");
            Course course = catalogCourse.course;
            if (credits != course.getCredits() || !career.equals(course.getCareer())
                    || !area.equals(course.getArea())) {
                throw new DataLoadException(selectionContext
                        + ": los datos del curso " + code + " difieren entre Prolog y catálogo");
            }
            selections.add(new Selection(course, group));
        }
        return selections;
    }

    private static Object required(Map<String, Object> object, String key, String context)
            throws DataLoadException {
        if (!object.containsKey(key)) {
            throw new DataLoadException(context + ": falta el campo obligatorio '" + key + "'");
        }
        return object.get(key);
    }

    private static Map<String, Object> object(Object value, String context)
            throws DataLoadException {
        if (!(value instanceof Map<?, ?>)) {
            throw new DataLoadException(context + " debe ser un objeto JSON");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
            if (!(entry.getKey() instanceof String)) {
                throw new DataLoadException(context + " contiene una clave no textual");
            }
            result.put((String) entry.getKey(), entry.getValue());
        }
        return result;
    }

    private static List<Object> array(Object value, String context) throws DataLoadException {
        if (!(value instanceof List<?>)) {
            throw new DataLoadException(context + " debe ser un arreglo JSON");
        }
        return new ArrayList<>((List<?>) value);
    }

    private static String text(Object value, String context) throws DataLoadException {
        if (!(value instanceof String) || ((String) value).isBlank()) {
            throw new DataLoadException(context + " debe ser texto no vacío");
        }
        return (String) value;
    }

    private static String string(Object value, String context) throws DataLoadException {
        if (!(value instanceof String)) {
            throw new DataLoadException(context + " debe ser texto");
        }
        return (String) value;
    }

    private static int integer(Object value, String context) throws DataLoadException {
        if (!(value instanceof BigDecimal)) {
            throw new DataLoadException(context + " debe ser un número entero");
        }
        try {
            return ((BigDecimal) value).intValueExact();
        } catch (ArithmeticException e) {
            throw new DataLoadException(context + " debe ser un entero dentro del rango permitido",
                    e);
        }
    }

    private static final class CatalogCourse {
        private final Course course;
        private final Map<Integer, Group> groups;

        private CatalogCourse(Course course, Map<Integer, Group> groups) {
            this.course = course;
            this.groups = groups;
        }
    }
}
