package com.lcxstar.snake;
import java.util.Random;

public class SnakeGameTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        SnakeGame g=new SnakeGame(new Random(5));
        check(g.state()==SnakeGame.State.READY,"initial state");
        check(g.body().size()==3,"initial body");
        check(!g.body().contains(g.food()),"food not on snake");
        g.start();g.turn(SnakeGame.Dir.LEFT);g.step();
        check(g.body().get(0).equals(new SnakeGame.Cell(11,12)),"reverse ignored");
        g.turn(SnakeGame.Dir.UP);g.turn(SnakeGame.Dir.LEFT);g.step();
        check(g.body().get(0).equals(new SnakeGame.Cell(11,11)),"one turn per tick");
        g.pause();g.step();check(g.body().get(0).y==11,"pause");
        g.start();for(int i=0;i<20;i++)g.step();check(g.state()==SnakeGame.State.LOST,"wall collision");
        g.reset();check(g.score()==0 && g.state()==SnakeGame.State.READY,"reset");
        SnakeGame eat=new SnakeGame(new Random(1){@Override public int nextInt(int bound){return 248;}});
        check(eat.food().equals(new SnakeGame.Cell(11,12)),"deterministic food");
        eat.start();eat.step();check(eat.score()==10 && eat.body().size()==4,"eat and grow");
        check(!eat.body().contains(eat.food()),"respawn");
        System.out.println("SnakeGame tests passed");
    }
}
