package PieceClass;

public class Location {
    public int row;
    public int col;

    public Location(int row, int col) {
        this.row = row;
        this.col = col;
    }

    @Override
    public boolean equals(Object o) {
        return this.row == ((Location) o).row && this.col == ((Location) o).col;
    }

    @Override
    public int hashCode() {
        return row * 31 + col;
    }

    @Override
    public String toString() {
        return "Location:(" + row + "," + col + ")";
    }
}
