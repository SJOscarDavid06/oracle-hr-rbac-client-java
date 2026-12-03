package dao;

/** Antigüedad en meses completos; se ordena por duración y se muestra en años y meses. */
public record Seniority(int months) implements Comparable<Seniority> {

    @Override
    public int compareTo(Seniority other) {
        return Integer.compare(months, other.months);
    }

    @Override
    public String toString() {
        return months / 12 + " y " + months % 12 + " m";
    }
}
