package model;

// Datos de un curso. El nombre viene del catálogo de C; el resto también está en la salida de Prolog.
public class Course {
    private final String code;
    private final String name;
    private final int credits;
    private final String career;
    private final String area;

    public Course(String code, String name, int credits, String career, String area) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.career = career;
        this.area = area;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public int getCredits() { return credits; }
    public String getCareer() { return career; }
    public String getArea() { return area; }
}
