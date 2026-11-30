package data;

import java.util.List;
import model.Combination;
import model.Course;
import model.Group;
import model.RejectedCombination;
import model.Selection;
import model.TimeBlock;
import model.ValidCombination;

// Datos de prueba para la etapa 4. Implementa CombinationRepository para que la interfaz no dependa de los JSON ni de Prolog.
public class SampleCombinationRepository implements CombinationRepository {

    @Override
    public List<Combination> loadCombinations() {
        Course ma1102 = new Course("MA1102", "cálculo diferencial e integral", 4,
                "Ingeniería en Computadores", "ciencias_basicas");
        Course fi1101 = new Course("FI1101", "física general i", 3,
                "Ingeniería en Computadores", "ciencias_basicas");
        Course ce1101 = new Course("CE1101", "introducción a la programación", 3,
                "Ingeniería en Computadores", "computacion");
        Course ia2204 = new Course("IA2204", "programación aplicada", 3,
                "Ingeniería Agrícola", "computacion");

        Group ma1 = new Group(1, List.of(new TimeBlock(0, 450, 560), new TimeBlock(2, 450, 560)));
        Group ma2 = new Group(2, List.of(new TimeBlock(1, 780, 890), new TimeBlock(3, 780, 890)));
        Group fi1 = new Group(1, List.of(new TimeBlock(0, 570, 680), new TimeBlock(2, 570, 680)));
        Group fi2 = new Group(2, List.of(new TimeBlock(1, 900, 1010), new TimeBlock(3, 900, 1010)));
        Group ce1 = new Group(1, List.of(new TimeBlock(4, 450, 680)));
        Group ce2 = new Group(2, List.of(new TimeBlock(0, 780, 1010)));
        Group ia1 = new Group(1, List.of(new TimeBlock(2, 780, 890)));

        return List.of(
            new ValidCombination(1,
                List.of(new Selection(ma1102, ma1), new Selection(fi1101, fi1), new Selection(ce1101, ce1)), 10),
            new ValidCombination(2,
                List.of(new Selection(ma1102, ma2), new Selection(fi1101, fi2)), 7),
            new ValidCombination(3,
                List.of(new Selection(ma1102, ma1), new Selection(ce1101, ce2)), 7),
            new RejectedCombination(4,
                List.of(new Selection(ce1101, ce1), new Selection(ia2204, ia1)), 6, "incompatibilidad")
        );
    }
}
