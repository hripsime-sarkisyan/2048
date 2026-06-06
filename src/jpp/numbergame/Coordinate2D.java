package jpp.numbergame;

import java.util.Objects;

public class Coordinate2D {

    private final int x;
    private final int y;

    public Coordinate2D(int x, int y){
        if(x < 0 || y< 0){
            throw new IllegalArgumentException();
        }
        this.x = x;
        this.y = y;
    }

    public int getX(){
        return x;
    }

    public int getY(){
        return y;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Coordinate2D coord = (Coordinate2D) other;
        return x == coord.x && y == coord.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString(){
        return "(" + x + "," + y + ")";
    }
}
