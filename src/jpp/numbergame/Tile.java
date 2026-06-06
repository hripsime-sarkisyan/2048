package jpp.numbergame;

import javafx.scene.shape.Rectangle;

import java.util.Objects;

public class Tile extends Rectangle {

    private final Coordinate2D coord;
    private int value;

    private boolean canCombine;

    public Tile(Coordinate2D coord, int value){
        if(value < 1){
            throw new IllegalArgumentException();
        }
        this.coord = coord;
        this.value = value;
    }

    public Coordinate2D getCoordinate(){
        return coord;
    }

    public int getValue(){
        return value;
    }

    public void setValue(int value){
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tile tile = (Tile) o;
        return value == tile.value && Objects.equals(coord, tile.coord);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coord, value);
    }

    public boolean combined() {
        return canCombine;
    }

    public void setCombined(boolean canCombine) {
        this.canCombine = canCombine;
    }
}
