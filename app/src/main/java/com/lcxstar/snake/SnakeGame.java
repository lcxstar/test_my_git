package com.lcxstar.snake;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/** Deterministic game rules, independent of Android UI. */
public final class SnakeGame {
    public static final int COLS = 20, ROWS = 24;
    public enum State { READY, RUNNING, PAUSED, LOST, WON }
    public enum Dir {
        UP(0,-1), DOWN(0,1), LEFT(-1,0), RIGHT(1,0);
        final int dx, dy;
        Dir(int dx, int dy) { this.dx=dx; this.dy=dy; }
    }
    public static final class Cell {
        public final int x,y;
        public Cell(int x,int y){this.x=x;this.y=y;}
        @Override public boolean equals(Object other) {
            if (!(other instanceof Cell)) return false;
            Cell c=(Cell)other; return x==c.x && y==c.y;
        }
        @Override public int hashCode(){return x*31+y;}
    }
    private final Random random;
    private final Deque<Cell> body = new ArrayDeque<>();
    private Dir direction, pending;
    private boolean turned;
    private State state;
    private Cell food;
    private int score;

    public SnakeGame(Random random){this.random=random;reset();}
    public void reset(){
        body.clear();
        body.add(new Cell(10,12));body.add(new Cell(9,12));body.add(new Cell(8,12));
        direction=pending=Dir.RIGHT; turned=false; score=0; state=State.READY;
        placeFood();
    }
    public List<Cell> body(){return Collections.unmodifiableList(new ArrayList<>(body));}
    public Cell food(){return food;}
    public int score(){return score;}
    public State state(){return state;}
    public void start(){if(state==State.READY || state==State.PAUSED)state=State.RUNNING;}
    public void pause(){if(state==State.RUNNING)state=State.PAUSED;}
    public void turn(Dir d){
        if(state!=State.RUNNING || turned || d==direction) return;
        if(d.dx==-direction.dx && d.dy==-direction.dy)return;
        pending=d;turned=true;
    }
    public void step(){
        if(state!=State.RUNNING)return;
        direction=pending;turned=false;
        Cell head=body.peekFirst(), next=new Cell(head.x+direction.dx,head.y+direction.dy);
        boolean grow=next.equals(food);
        if(next.x<0||next.y<0||next.x>=COLS||next.y>=ROWS||
                (body.contains(next) && (grow || !next.equals(body.peekLast())))){
            state=State.LOST;return;
        }
        if(!grow)body.removeLast();
        body.addFirst(next);
        if(grow){score+=10;placeFood();}
    }
    private void placeFood(){
        ArrayList<Cell> free=new ArrayList<>();
        for(int y=0;y<ROWS;y++)for(int x=0;x<COLS;x++){
            Cell c=new Cell(x,y);if(!body.contains(c))free.add(c);
        }
        if(free.isEmpty()){food=null;state=State.WON;}
        else food=free.get(random.nextInt(free.size()));
    }
}
