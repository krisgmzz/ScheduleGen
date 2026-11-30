package model;

import java.util.List;

// Un grupo ofertado de un curso, con los bloques horarios en que se imparte.
public class Group {
    private final int number;
    private final List<TimeBlock> blocks;

    public Group(int number, List<TimeBlock> blocks) {
        this.number = number;
        this.blocks = List.copyOf(blocks); // copia inmutable: nadie la modifica por fuera
    }

    public int getNumber() { return number; }
    public List<TimeBlock> getBlocks() { return blocks; }
}
