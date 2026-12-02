package com.lcxstar.snake;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Random;
import java.util.List;

public final class MainActivity extends Activity {
    private static final int BG=0xff10231c, PANEL=0xff1a3027, GREEN=0xff8fe3a4, WHITE=0xffedf5ed;
    private final SnakeGame game=new SnakeGame(new Random());
    private final Handler handler=new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private Board board;
    private TextView score, status, best;
    private Button start, difficulty;
    private int level=1, record=0;
    private final String[] names={"休闲","经典","挑战"};
    private final int[] delays={230,150,95};
    private final Runnable tick=new Runnable(){
        public void run(){
            if(game.state()!=SnakeGame.State.RUNNING)return;
            game.step(); refresh();
            if(game.state()==SnakeGame.State.RUNNING)handler.postDelayed(this,Math.max(65,delays[level]-game.score()/10*3));
        }
    };
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        prefs=getSharedPreferences("snake",MODE_PRIVATE);
        record=prefs.getInt("best",0); level=Math.max(0,Math.min(2,prefs.getInt("level",1)));
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16),dp(8),dp(16),dp(8));root.setBackgroundColor(BG);
        TextView title=label("SNAKE  /  贪吃蛇",24,GREEN);title.setGravity(Gravity.CENTER);
        root.addView(title);
        LinearLayout scores=row();
        score=label("",19,WHITE);best=label("",19,GREEN);
        scores.addView(score,new LinearLayout.LayoutParams(0,-2,1));
        scores.addView(best,new LinearLayout.LayoutParams(0,-2,1));best.setGravity(Gravity.RIGHT);
        root.addView(scores);
        board=new Board(this);
        root.addView(board,new LinearLayout.LayoutParams(-1,0,1));
        status=label("",14,WHITE);status.setGravity(Gravity.CENTER);root.addView(status);
        LinearLayout actions=row();
        start=button("开始",()->toggle());
        difficulty=button("",()->{if(game.state()!=SnakeGame.State.RUNNING){level=(level+1)%3;prefs.edit().putInt("level",level).apply();refresh();}});
        actions.addView(start,new LinearLayout.LayoutParams(0,dp(46),1));
        actions.addView(difficulty,new LinearLayout.LayoutParams(0,dp(46),1));
        root.addView(actions);
        LinearLayout up=row();up.setGravity(Gravity.CENTER);
        up.addView(button("▲",()->turn(SnakeGame.Dir.UP)),new LinearLayout.LayoutParams(dp(82),dp(48)));root.addView(up);
        LinearLayout bottom=row();bottom.setGravity(Gravity.CENTER);
        bottom.addView(button("◀",()->turn(SnakeGame.Dir.LEFT)),new LinearLayout.LayoutParams(dp(82),dp(48)));
        bottom.addView(button("▼",()->turn(SnakeGame.Dir.DOWN)),new LinearLayout.LayoutParams(dp(82),dp(48)));
        bottom.addView(button("▶",()->turn(SnakeGame.Dir.RIGHT)),new LinearLayout.LayoutParams(dp(82),dp(48)));root.addView(bottom);
        setContentView(root);refresh();
    }
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private LinearLayout row(){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);return r;}
    private TextView label(String t,int size,int color){
        TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);v.setPadding(0,dp(4),0,dp(4));return v;
    }
    private Button button(String t,Runnable action){
        Button b=new Button(this);b.setText(t);b.setTextSize(15);b.setAllCaps(false);b.setTextColor(WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff345044));b.setOnClickListener(v->action.run());return b;
    }
    private void turn(SnakeGame.Dir d){game.turn(d);board.invalidate();}
    private void toggle(){
        handler.removeCallbacks(tick);
        if(game.state()==SnakeGame.State.RUNNING)game.pause();
        else{
            if(game.state()==SnakeGame.State.LOST||game.state()==SnakeGame.State.WON)game.reset();
            game.start();handler.postDelayed(tick,delays[level]);
        }
        refresh();
    }
    private void refresh(){
        if(game.score()>record){record=game.score();prefs.edit().putInt("best",record).apply();}
        score.setText("得分  "+game.score());best.setText("最高  "+record);
        difficulty.setText("难度："+names[level]);difficulty.setEnabled(game.state()!=SnakeGame.State.RUNNING);
        switch(game.state()){
            case READY: start.setText("开始");status.setText("滑动屏幕或按方向键");break;
            case RUNNING: start.setText("暂停");status.setText("吃到食物 +10 分");break;
            case PAUSED: start.setText("继续");status.setText("游戏已暂停");break;
            case LOST: start.setText("重新开始");status.setText("游戏结束 · 再试一次");break;
            case WON: start.setText("重新开始");status.setText("挑战成功！");break;
        }
        board.invalidate();
    }
    @Override protected void onPause(){
        super.onPause();handler.removeCallbacks(tick);game.pause();if(board!=null)refresh();
    }
    @Override protected void onDestroy(){handler.removeCallbacks(tick);super.onDestroy();}
    private final class Board extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private float downX,downY;
        Board(Context c){super(c);setContentDescription("贪吃蛇游戏区域，滑动控制方向");setFocusable(true);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);
            float s=Math.min((float)getWidth()/SnakeGame.COLS,(float)getHeight()/SnakeGame.ROWS);
            if(s<=0)return;
            float w=s*SnakeGame.COLS,h=s*SnakeGame.ROWS,l=(getWidth()-w)/2,t=(getHeight()-h)/2;
            p.setColor(PANEL);c.drawRoundRect(new RectF(l,t,l+w,t+h),dp(8),dp(8),p);
            p.setColor(0xff253e33);p.setStrokeWidth(1);
            for(int i=1;i<SnakeGame.COLS;i++)c.drawLine(l+i*s,t,l+i*s,t+h,p);
            for(int i=1;i<SnakeGame.ROWS;i++)c.drawLine(l,t+i*s,l+w,t+i*s,p);
            SnakeGame.Cell food=game.food();
            if(food!=null){
                p.setColor(0xffef7b66);c.drawCircle(l+(food.x+.5f)*s,t+(food.y+.5f)*s,s*.36f,p);
            }
            List<SnakeGame.Cell> cells=game.body();
            for(int i=cells.size()-1;i>=0;i--){
                SnakeGame.Cell v=cells.get(i);float x=l+v.x*s,y=t+v.y*s;
                p.setColor(i==0?0xffbcf58a:0xff59b77d);
                c.drawRoundRect(new RectF(x+1,y+1,x+s-1,y+s-1),s*.2f,s*.2f,p);
                if(i==0){p.setColor(BG);c.drawCircle(x+s*.36f,y+s*.36f,s*.09f,p);c.drawCircle(x+s*.68f,y+s*.36f,s*.09f,p);}
            }
            if(game.state()!=SnakeGame.State.RUNNING){
                p.setColor(0xB010231c);c.drawRoundRect(new RectF(l,t+h*.39f,l+w,t+h*.61f),dp(8),dp(8),p);
                p.setColor(WHITE);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.min(dp(24),w/7));
                String msg=game.state()==SnakeGame.State.LOST?"GAME OVER":game.state()==SnakeGame.State.WON?"YOU WIN":game.state()==SnakeGame.State.PAUSED?"PAUSED":"READY?";
                c.drawText(msg,l+w/2,t+h/2+p.getTextSize()/3,p);
            }
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
            if(e.getActionMasked()==MotionEvent.ACTION_UP){
                float dx=e.getX()-downX,dy=e.getY()-downY;
                if(Math.max(Math.abs(dx),Math.abs(dy))>=dp(15)){
                    turn(Math.abs(dx)>Math.abs(dy)?(dx>0?SnakeGame.Dir.RIGHT:SnakeGame.Dir.LEFT):(dy>0?SnakeGame.Dir.DOWN:SnakeGame.Dir.UP));
                }else performClick();
                return true;
            }
            return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
    }
}
