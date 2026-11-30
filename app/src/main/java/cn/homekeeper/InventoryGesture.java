package cn.homekeeper;

import android.view.*;
import android.animation.ValueAnimator;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;

/** Direction lock keeps vertical scrolling, horizontal deletion and long-press sorting distinct. */
final class InventoryGesture implements View.OnTouchListener {
 private final MainActivity a;private final LinearLayout container;private final int index;private final String group;
 private float x,y;private boolean swiping,dragging,cancelled;private int target;private View row;private VelocityTracker velocity;private Runnable hold;
 InventoryGesture(MainActivity activity,LinearLayout list,int index,String group){a=activity;container=list;this.index=index;this.group=group;}
 public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){
  case MotionEvent.ACTION_DOWN:
   row=v;x=e.getRawX();y=e.getRawY();target=index;swiping=false;dragging=false;cancelled=false;velocity=VelocityTracker.obtain();velocity.addMovement(e);
   hold=()->{if(cancelled||swiping)return;dragging=true;row.getParent().requestDisallowInterceptTouchEvent(true);row.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);row.animate().scaleX(1.025f).scaleY(1.025f).translationZ(a.dp(12)).setDuration(140).start();};v.postDelayed(hold,450);return true;
  case MotionEvent.ACTION_MOVE:
   if(velocity!=null)velocity.addMovement(e);float dx=e.getRawX()-x,dy=e.getRawY()-y;
   if(!dragging&&!swiping&&(Math.abs(dx)>a.dp(12)||Math.abs(dy)>a.dp(12))){v.removeCallbacks(hold);if(Math.abs(dx)>Math.abs(dy)*1.2f&&dx<0){swiping=true;v.getParent().requestDisallowInterceptTouchEvent(true);}else{cancelled=true;return false;}}
   if(swiping)v.setTranslationX(Math.min(0,dx));
   if(dragging){v.setTranslationY(dy);updateTarget(e.getRawY());}return true;
  case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:
   v.removeCallbacks(hold);if(velocity!=null){velocity.recycle();velocity=null;}v.getParent().requestDisallowInterceptTouchEvent(false);
   if(e.getActionMasked()==MotionEvent.ACTION_UP&&dragging){clearOffsets();v.animate().scaleX(1).scaleY(1).translationZ(0).translationY(0).setInterpolator(new OvershootInterpolator(.8f)).setDuration(220).withEndAction(()->{if(target!=index)a.reorderInventory(index,target);}).start();}
   else if(e.getActionMasked()==MotionEvent.ACTION_UP&&swiping&&-v.getTranslationX()>v.getWidth()*.5f){v.animate().translationX(-v.getWidth()).alpha(0).setDuration(180).withEndAction(()->collapse(v)).start();}
   else{clearOffsets();v.animate().translationX(0).translationY(0).translationZ(0).scaleX(1).scaleY(1).setInterpolator(new OvershootInterpolator(.7f)).setDuration(250).start();if(!dragging&&!swiping&&!cancelled&&e.getActionMasked()==MotionEvent.ACTION_UP)v.performClick();}return true;
 }return true;}
 private void updateTarget(float rawY){int best=index;float closest=Float.MAX_VALUE;for(int i=0;i<container.getChildCount();i++){View child=container.getChildAt(i);Object tag=child.getTag();if(!(tag instanceof InventoryTag))continue;InventoryTag t=(InventoryTag)tag;if(!group.equals(t.group))continue;int[] loc=new int[2];child.getLocationOnScreen(loc);float center=loc[1]-child.getTranslationY()+child.getHeight()/2f;float distance=Math.abs(rawY-center);if(distance<closest){closest=distance;best=t.index;}}
  if(best==target)return;target=best;for(int i=0;i<container.getChildCount();i++){View child=container.getChildAt(i);Object tag=child.getTag();if(!(tag instanceof InventoryTag)||child==row)continue;InventoryTag t=(InventoryTag)tag;if(!group.equals(t.group))continue;float offset=target>index&&t.index>index&&t.index<=target?-row.getHeight():target<index&&t.index>=target&&t.index<index?row.getHeight():0;child.animate().translationY(offset).setInterpolator(new OvershootInterpolator(.6f)).setDuration(180).start();}}
 private void clearOffsets(){for(int i=0;i<container.getChildCount();i++){View child=container.getChildAt(i);if(child!=row&&child.getTag() instanceof InventoryTag)child.animate().translationY(0).setDuration(160).start();}}
 private void collapse(View v){ValueAnimator animation=ValueAnimator.ofInt(v.getHeight(),0);animation.setDuration(180);animation.addUpdateListener(t->{ViewGroup.LayoutParams p=v.getLayoutParams();p.height=(Integer)t.getAnimatedValue();v.setLayoutParams(p);});animation.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator animation){a.swipeDelete(index);}});animation.start();}
 static final class InventoryTag {final int index;final String group;InventoryTag(int i,String g){index=i;group=g;}}
}
