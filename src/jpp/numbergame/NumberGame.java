package jpp.numbergame;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class NumberGame {


    int points;
    int width;
    int height;
    int initialTiles;
    public Tile [][] field;       //2D list

    public NumberGame(int width, int height){
        if(width < 1 || height <1){
            throw new IllegalArgumentException();
        }
        points = 0;
        this.width = width;
        this.height =height;
        field = new Tile[height][width];
    }

    public NumberGame(int width, int height, int initialTiles){
        if(width < 1 || height <1){
            throw new IllegalArgumentException();
        }
        if(initialTiles< 0 || initialTiles> width* height){
            throw new IllegalArgumentException();
        }
        points = 0;
        this.height = height;
        this.width = width;
        this.initialTiles = initialTiles;
        field = new Tile[height][width];

        // add random initial Tiles
        while(initialTiles != 0){
            addRandomTile();
            initialTiles --;
        }
    }


    public int get(Coordinate2D coord){
       return get(coord.getX(), coord.getY());
    }

    public int get(int x, int y){
        if(x < 0 || x >= width || y< 0 || y >= height){
            throw new IndexOutOfBoundsException("The coordinte is out of field");
        }
        if(field[y][x] == null){
            return 0;
        }
       return field[y][x].getValue();
    }

    public int getPoints(){
        return points;
    }

    public boolean isFull(){
        for(int i = 0; i< height ; i++){
            for ( int j = 0; j< width; j++){
                if(get(j,i) == 0){
                    return false;       // if there is at least one tile free, then false
                }
            }
        }
        return true;
    }
    
    public Tile addRandomTile(){
        // here in the list the probability is 90% for 2 and 10% for 4.
        int[] numsToGenerate = new int[] {2,2,2,2,2,4,2,2,2,2};
        Random random = new Random();
        random.setSeed(0);
        int rand = random.nextInt(numsToGenerate.length);
        int value = numsToGenerate[rand];
        List<Coordinate2D> free = new ArrayList<>();
        // generate the free places
        for(int i = 0; i< height ; i++){
            for ( int j = 0; j< width; j++){
                if(get(j,i) == 0){
                    free.add(new Coordinate2D(i,j));
                }
            }
        }
        if(free.isEmpty()){
            throw new TileExistsException();
        }
        Coordinate2D coord = free.get(random.nextInt(free.size()));
        field[coord.getX()][coord.getY()] = new Tile(coord, value);
        return new Tile(coord, value); 
    }

    public Tile addTile(int x, int y, int value){
       if( field[y][x] != null){
           throw new TileExistsException();
       }
        field[y][x] = new Tile(new Coordinate2D(x,y), value);
       return new Tile(new Coordinate2D(x,y), value);
    }

    public List<Move> merge(int rowOrCol, Direction dir){
        List<Move> moves = new ArrayList<>();
        int rows = height-1;
        int cols = width-1;
        if (dir == Direction.RIGHT){
            // rowOrCol = row
            for(int i =cols; i>=0; i--){
                if(i-1>=0 && field[rowOrCol][i] != null && field[rowOrCol][i-1] !=null){
                    if(!field[rowOrCol][i].combined() && !field[rowOrCol][i - 1].combined()
                            && get(i, rowOrCol) == get(i - 1, rowOrCol)){
                        // if didn't combine and values are same, merge and save the moves
                        Coordinate2D oldCoord = field[rowOrCol][i - 1].getCoordinate(); // it is moved, but the coordinate didn't change
                        Coordinate2D newCoord = new Coordinate2D(i,  rowOrCol);
                        // if both of the merging tiles changed, change both
                        if(!Objects.equals(field[rowOrCol][i].getCoordinate(), new Coordinate2D(i, rowOrCol))) {
                            moves.add(new Move(field[rowOrCol][i].getCoordinate(), newCoord, field[rowOrCol][i].getValue(), field[rowOrCol][i].getValue()));
                        }
                        moves.add(new Move(oldCoord, newCoord, field[rowOrCol][i].getValue(), field[rowOrCol][i].getValue()*2));
                        field[rowOrCol][i] = new Tile(new Coordinate2D(i, rowOrCol), field[rowOrCol][i].getValue()*2);
                        points += field[rowOrCol][i].getValue();
                        field[rowOrCol][i - 1] = null;      // remove the combined tile
                        field[rowOrCol][i].setCombined(true);   // this one can't be combined anymore
                    }
                }
            }
        }
        if(dir == Direction.LEFT){
            // rowOrCol = row
            for(int i =0; i<=cols; i++){
                if(i+1 <= cols && field[rowOrCol][i] != null && field[rowOrCol][i+1] !=null){
                    if(!field[rowOrCol][i].combined() && !field[rowOrCol][i + 1].combined()
                            && get(i, rowOrCol) == get(i + 1, rowOrCol)){
                        // if didn't combine and values are same, merge and save the moves
                        Coordinate2D oldCoord = field[rowOrCol][i + 1].getCoordinate(); // it is moved, but the coordinate didn't change
                        Coordinate2D newCoord = new Coordinate2D(i,  rowOrCol);
                        // if both of the merging tiles changed, change both
                        if(!Objects.equals(field[rowOrCol][i].getCoordinate(), new Coordinate2D(i, rowOrCol))) {
                            moves.add(new Move(field[rowOrCol][i].getCoordinate(), newCoord, field[rowOrCol][i].getValue(), field[rowOrCol][i].getValue()));
                        }
                        moves.add(new Move(oldCoord, newCoord, field[rowOrCol][i].getValue(), field[rowOrCol][i].getValue()*2));
                        field[rowOrCol][i] = new Tile(new Coordinate2D(i, rowOrCol), field[rowOrCol][i].getValue()*2);
                        points += field[rowOrCol][i].getValue();
                        field[rowOrCol][i + 1] = null;      // remove the combined tile
                        field[rowOrCol][i].setCombined(true);   // this one can't be combined anymore
                    }
                }
            }
        }
        else if(dir == Direction.UP){
            // rowOrCol = col
            for(int i =0; i<=rows; i++){
                if(i+1 <= rows && field[i][rowOrCol] != null && field[i+1][rowOrCol] !=null){
                    if(!field[i][rowOrCol].combined() && !field[i+1][rowOrCol].combined()
                            && get(rowOrCol, i) == get(rowOrCol, i + 1)){
                        // if didn't combine and values are same, merge and save the moves
                        Coordinate2D oldCoord = field[i+1][rowOrCol].getCoordinate(); // it is moved, but the coordinate didn't change
                        Coordinate2D newCoord = new Coordinate2D(rowOrCol,  i);
                        // if both of the merging tiles changed, change both
                        if(!Objects.equals(field[i][rowOrCol].getCoordinate(), new Coordinate2D(rowOrCol, i))) {
                            moves.add(new Move(field[i][rowOrCol].getCoordinate(), newCoord, field[i][rowOrCol].getValue(), field[i][rowOrCol].getValue()));
                        }
                        moves.add(new Move(oldCoord, newCoord, field[i][rowOrCol].getValue(), field[i][rowOrCol].getValue()*2));
                        field[i][rowOrCol] = new Tile(new Coordinate2D(rowOrCol, i), field[i][rowOrCol].getValue()*2);
                        points += field[i][rowOrCol].getValue();
                        field[i+1][rowOrCol] = null;      // remove the combined tile
                        field[i][rowOrCol].setCombined(true);   // this one can't be combined anymore
                    }

                }
            }
        }
        else if(dir == Direction.DOWN){
            // rowOrCol = col
            for(int i =rows; i>=0; i--){
                if(i-1 >=0 && field[i][rowOrCol] != null && field[i-1][rowOrCol] !=null){
                    if(!field[i][rowOrCol].combined() && !field[i-1][rowOrCol].combined()
                            && get(rowOrCol, i) == get(rowOrCol, i - 1)){
                        // if didn't combine and values are same, merge and save the moves
                        Coordinate2D oldCoord = field[i-1][rowOrCol].getCoordinate(); // it is moved, but the coordinate didn't change
                        Coordinate2D newCoord = new Coordinate2D(rowOrCol,  i);
                        // if both of the merging tiles changed, change both
                        if(!Objects.equals(field[i][rowOrCol].getCoordinate(), new Coordinate2D(rowOrCol, i))) {
                            moves.add(new Move(field[i][rowOrCol].getCoordinate(), newCoord, field[i][rowOrCol].getValue(), field[i][rowOrCol].getValue()));
                        }
                        moves.add(new Move(oldCoord, newCoord, field[i][rowOrCol].getValue(), field[i][rowOrCol].getValue()*2));
                        field[i][rowOrCol] = new Tile(new Coordinate2D(rowOrCol, i), field[i][rowOrCol].getValue()*2);
                        points += field[i][rowOrCol].getValue();
                        field[i-1][rowOrCol] = null;      // remove the combined tile
                        field[i][rowOrCol].setCombined(true);   // this one can't be combined anymore
                    }
                }
            }
        }
        return moves;
    }

    public void removeZeros(int rowORCol, Direction dir){
        List<Tile> tiles = new ArrayList<>();
        int countZeros = 0;
        int rows = height-1;
        int cols = width-1;
        if(dir == Direction.RIGHT || dir == Direction.LEFT){
            // rowOrCol = row
            for(int i = 0 ; i<=cols; i++){
                if(field[rowORCol][i] == null){
                    countZeros++;
                }
                else{
                    tiles.add(field[rowORCol][i]);
                }
            }
            int size = tiles.size();
            int count2 = countZeros;
            for (int i = 0; i<=cols; i++){
                if(dir == Direction.RIGHT) {
                    if (countZeros != 0) {
                        field[rowORCol][i] = null;
                        countZeros--;
                    } else {
                        field[rowORCol][i] = tiles.get(i - count2);
                    }
                }
                else { // left
                    if(size != 0){
                        field[rowORCol][i] = tiles.get(i);
                        size --;
                    }
                    else{
                        field[rowORCol][i] = null;
                    }
                }
            }
        }
        else if(dir == Direction.DOWN || dir == Direction.UP){
            //rowOrCol = col
            for(int i = 0 ; i<=rows; i++){
                if(field[i][rowORCol] == null){
                    countZeros++;
                }
                else{
                    tiles.add(field[i][rowORCol]);
                }
            }
            int size = tiles.size();
            int count2 = countZeros;
            for (int i = 0; i<=rows; i++){
                if(dir == Direction.DOWN) {
                    if (countZeros != 0) {
                        field[i][rowORCol] = null;
                        countZeros--;
                    } else {
                        field[i][rowORCol] = tiles.get(i - count2);
                    }
                }
                else { // up
                    if(size != 0){
                        field[i][rowORCol] = tiles.get(i);
                        size --;
                    }
                    else{
                        field[i][rowORCol] = null;
                    }
                }
            }
        }
        else {
            System.out.println("not a valid direction!");
        }
    }

    public List<Move> move(Direction dir){
        List<Move> moves = new ArrayList<>();
        int rows = height-1;
        int cols = width-1;
        if(dir == Direction.RIGHT || dir == Direction.LEFT){
            for(int i = 0; i<=rows; i++){
                List<Move> movesForThisRow = new ArrayList<>();
                removeZeros(i, dir);
                boolean merged = false;
                while(!merged){
                    List<Move> movesAfterMerge = merge(i, dir);
                    merged = movesAfterMerge.isEmpty();         //row number,  direction, if not empty, then there was a merge
                    removeZeros(i, dir);            // remove 0s from which line
                    movesForThisRow.addAll(movesAfterMerge);
                }
                moves.addAll(movesForThisRow);
            }
        }
        else if(dir == Direction.DOWN || dir == Direction.UP){
            for(int i = 0; i<=cols; i++){
                List<Move> movesForThisCol = new ArrayList<>();
                removeZeros(i, dir);
                boolean merged = false;
                while(!merged){
                    List<Move> movesAfterMerge = merge(i, dir);
                    merged = movesAfterMerge.isEmpty();         //row number,  direction, if not empty, then there was a merge
                    removeZeros(i, dir);            // remove 0s from which line
                    movesForThisCol.addAll(movesAfterMerge);
                }
                moves.addAll(movesForThisCol);
            }
        }
        //check the coordinates, if not same add a move
        for(int i = 0; i<=cols; i++){
            for(int j= 0; j<=rows; j++){
                if(field[j][i] != null){
                    if(!Objects.equals(field[j][i].getCoordinate(), new Coordinate2D(i, j))){
                        moves.add(new Move(field[j][i].getCoordinate(), new Coordinate2D(i, j), field[j][i].getValue()));
                        field[j][i] = new Tile(new Coordinate2D(i,j), field[j][i].getValue());
                    }
                    // reset the combined property (set all Tiles to combined = false)
                    field[j][i].setCombined(false);
                }
            }
        }
        return moves;
    }


    public boolean canMove(Direction dir){
        int tempPoints = points;
        Tile[][] temp = new Tile[height][width];

        // deep copy
        for(int i = 0; i<height; i++){
            for (int j= 0; j<width; j++){
                temp[i][j] = field[i][j];
            }
        }
        boolean moved = !move(dir).isEmpty();
        field = temp;
        points = tempPoints;
        return moved;
    }

    public boolean canMove(){
        return canMove(Direction.DOWN) || canMove(Direction.UP) || canMove(Direction.LEFT) || canMove(Direction.RIGHT);
    }


}
