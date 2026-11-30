package cn.homekeeper;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ScrollView;
import android.widget.TextView;

/** Local refresh only: reloads the data already stored on this device. */
final class ElasticScrollView extends ScrollView {
 private final float density; private float downX,downY; private boolean pulling,refreshing; private TextView indicator; private Runnable refresh;
 ElasticScrollView(Context c){super(c);density=getResources().getDisplayMetrics().density;setOverScrollMode(OVER_SCROLL_NEVER);}
 void configure(TextView icon,Runnable action){indicator=icon;refresh=action;}
 @Override public boolean onInterceptTouchEvent(MotionEvent e){
  if(refresh==null||refreshing)return super.onInterceptTouchEvent(e);
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN: downX=e.getX();downY=e.getY();pulling=false;break;
   case MotionEvent.ACTION_MOVE: float dx=e.getX()-downX,dy=e.getY()-downY;if(getScrollY()==0&&dy>12*density&&dy>Math.abs(dx)*1.3f){pulling=true;return true;}break;
   case MotionEvent.ACTION_CANCEL: pulling=false;break;
  }
  return super.onInterceptTouchEvent(e);
 }
 @Override public boolean onTouchEvent(MotionEvent e){
  if(!pulling)return super.onTouchEvent(e);
  View content=getChildAt(0);if(content==null)return false;
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_MOVE:
    float raw=Math.max(0,e.getY()-downY),limit=150*density;
    float distance=(float)(limit*(1-Math.exp(-raw/limit)));content.setTranslationY(distance);
    if(indicator!=null){indicator.setAlpha(Math.min(1,distance/(55*density)));indicator.setRotation(distance/density*3);indicator.setContentDescription(distance>72*density?"松开刷新":"下拉刷新");}return true;
   case MotionEvent.ACTION_UP:
   case MotionEvent.ACTION_CANCEL:
    boolean run=e.getActionMasked()==MotionEvent.ACTION_UP&&content.getTranslationY()>72*density;pulling=false;
    if(run){refreshing=true;if(indicator!=null)indicator.setContentDescription("正在刷新");content.animate().translationY(48*density).setDuration(150).withEndAction(()->postDelayed(()->{refreshing=false;if(refresh!=null)refresh.run();settle(content);},400)).start();}
    else settle(content);return true;
  }
  return true;
 }
 private void settle(View content){content.animate().translationY(0).setInterpolator(new OvershootInterpolator(.8f)).setDuration(400).start();if(indicator!=null)indicator.animate().alpha(0).setDuration(300).start();}
}
