package model;

import java.util.List;

// Un par curso-grupo elegido dentro de una combinación.
public class Selection {
    private final Course course;
    private final Group group;

    public Selection(Course course, Group group) {
        this.course = course;
        this.group = group;
    }

    public Course getCourse() { return course; }
    public Group getGroup() { return group; }

    // Atajos para que la interfaz no tenga que navegar los objetos internos.
    public String getCode() { return course.getCode(); }
    public String getName() { return course.getName(); }
    public int getCredits() { return course.getCredits(); }
    public int getGroupNumber() { return group.getNumber(); }
    public List<TimeBlock> getBlocks() { return group.getBlocks(); }
}
