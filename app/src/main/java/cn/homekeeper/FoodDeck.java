package cn.homekeeper;

import android.graphics.Color;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import org.json.JSONObject;
import java.util.ArrayList;

/** A browse-only deck: throwing a card changes the view, never the stock. */
final class FoodDeck extends FrameLayout {
 private final MainActivity a;private final ArrayList<Integer> indices=new ArrayList<>();private int current=0;private View top,below;private float x,y;private boolean locked,moving;private VelocityTracker velocity;
 FoodDeck(MainActivity activity){super(activity);a=activity;setClipChildren(false);for(int i=0;i<a.items.length();i++){JSONObject o=a.items.optJSONObject(i);if(a.n(o,"qty")>0&&a.inventoryKind(o).equals("食品"))indices.add(i);}render();}
 private void render(){removeAllViews();if(indices.isEmpty()){TextView empty=a.text("添加食材后，在这里滑动浏览",15,a.green);empty.setGravity(Gravity.CENTER);empty.setBackground(a.glass(0xffeaf3e3,20));addView(empty,new LayoutParams(-1,-1));return;}
  if(indices.size()>1){below=card(indices.get((current+1)%indices.size()));below.setScaleX(.95f);below.setScaleY(.95f);below.setTranslationY(a.dp(8));addView(below,new LayoutParams(-1,-1));}else below=null;
  top=card(indices.get(current));top.setContentDescription("食材卡片，左右滑动浏览，点击查看详情");top.setFocusable(true);top.setOnClickListener(v->a.itemDetails(indices.get(current)));addView(top,new LayoutParams(-1,-1));top.setOnTouchListener(this::touch);
 }
 private View card(int index){JSONObject item=a.items.optJSONObject(index);FrameLayout panel=new FrameLayout(a);panel.setBackground(a.glass(0xffdbe8d2,22));panel.setClipToOutline(true);
  ImageView image=new ImageView(a);int res=a.getResources().getIdentifier(a.itemImage(item),"drawable",a.getPackageName());if(res!=0)image.setImageResource(res);image.setScaleType(ImageView.ScaleType.CENTER_CROP);panel.addView(image,new LayoutParams(-1,-1));
  LinearLayout text=a.column();text.setPadding(a.dp(16),a.dp(10),a.dp(16),a.dp(10));text.setBackground(a.glass(0xe828513e,18));a.label(text,"食材卡片  /  "+(current+1)+" · "+indices.size(),12,0xffdcefd0,true);a.label(text,a.s(item,"name"),23,0xfff8fff4,true);a.label(text,a.num(a.n(item,"qty"))+a.s(item,"unit")+"  ·  "+(a.itemDateIsSuggested(item)?"建议 · ":"记录 · ")+a.due(a.itemDate(item)),13,0xffe0efda,false);LayoutParams p=new LayoutParams(-2,-2,Gravity.LEFT|Gravity.BOTTOM);p.setMargins(a.dp(12),0,0,a.dp(12));panel.addView(text,p);return panel;
 }
 private boolean touch(View v,MotionEvent e){if(locked)return true;switch(e.getActionMasked()){
  case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();moving=false;velocity=VelocityTracker.obtain();velocity.addMovement(e);return true;
  case MotionEvent.ACTION_MOVE:velocity.addMovement(e);float dx=e.getRawX()-x,dy=e.getRawY()-y;if(!moving&&Math.abs(dy)>a.dp(10)&&Math.abs(dy)>Math.abs(dx)){getParent().requestDisallowInterceptTouchEvent(false);return false;}if(Math.abs(dx)>a.dp(8)&&Math.abs(dx)>Math.abs(dy)){moving=true;getParent().requestDisallowInterceptTouchEvent(true);}if(moving){v.setTranslationX(dx);v.setRotation(Math.max(-15,Math.min(15,dx/getWidth()*15)));if(below!=null){float f=Math.min(1,Math.abs(dx)/(getWidth()*.4f));below.setScaleX(.95f+.05f*f);below.setScaleY(.95f+.05f*f);below.setTranslationY(a.dp(8)*(1-f));}}return true;
  case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:
   velocity.addMovement(e);velocity.computeCurrentVelocity(1000);float speed=velocity.getXVelocity();velocity.recycle();velocity=null;getParent().requestDisallowInterceptTouchEvent(false);float displacement=v.getTranslationX();
   if(e.getActionMasked()==MotionEvent.ACTION_UP&&moving&&indices.size()>1&&(Math.abs(displacement)>getWidth()*.33f||(Math.abs(displacement)>a.dp(35)&&Math.abs(speed)>a.dp(700)))){locked=true;float dir=Math.signum(displacement);v.animate().translationX(dir*getWidth()*1.3f).rotation(dir*20).alpha(0).setDuration(220).withEndAction(()->{current=(current+1)%indices.size();locked=false;render();}).start();if(below!=null)below.animate().scaleX(1).scaleY(1).translationY(0).setDuration(220).start();}
   else if(!moving&&e.getActionMasked()==MotionEvent.ACTION_UP){v.performClick();}
   else {v.animate().translationX(0).rotation(0).setInterpolator(new OvershootInterpolator(.7f)).setDuration(300).start();if(below!=null)below.animate().scaleX(.95f).scaleY(.95f).translationY(a.dp(8)).setDuration(250).start();}return true;
 }return true;}
}
