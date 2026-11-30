package cn.homekeeper;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.widget.Button;

/** Native design tokens and shared component treatments. Values live in Android resources. */
final class UiTheme {
 final int primary,primaryDeep,accent,background,surface,text,secondary,warning,danger,onPrimary;
 final int spaceSm,spaceMd,spaceLg,cardRadius,buttonRadius,minTouch,iconSize;
 final float bodySp,titleSp;
 private final Context context;

 UiTheme(Context c){
  context=c;primary=c.getColor(R.color.ui_primary);primaryDeep=c.getColor(R.color.ui_primary_deep);
  accent=c.getColor(R.color.ui_accent);background=c.getColor(R.color.ui_background);surface=c.getColor(R.color.ui_surface);
  text=c.getColor(R.color.ui_text_primary);secondary=c.getColor(R.color.ui_text_secondary);warning=c.getColor(R.color.ui_warning);
  danger=c.getColor(R.color.ui_danger);onPrimary=c.getColor(R.color.ui_on_primary);
  spaceSm=px(R.dimen.ui_space_sm);spaceMd=px(R.dimen.ui_space_md);spaceLg=px(R.dimen.ui_space_lg);
  cardRadius=px(R.dimen.ui_radius_card);buttonRadius=px(R.dimen.ui_radius_button);minTouch=px(R.dimen.ui_min_touch);iconSize=px(R.dimen.ui_icon_size);
  float scale=c.getResources().getDisplayMetrics().scaledDensity;
  bodySp=c.getResources().getDimension(R.dimen.ui_text_body)/scale;titleSp=c.getResources().getDimension(R.dimen.ui_text_title)/scale;
 }
 private int px(int id){return context.getResources().getDimensionPixelSize(id);}
 GradientDrawable surface(int color,int radiusPx){GradientDrawable shape=new GradientDrawable();shape.setColor(color);shape.setCornerRadius(radiusPx);shape.setStroke(Math.max(1,px(R.dimen.ui_space_xs)/4),0x99ffffff);return shape;}
 void pressFeedback(Button button){
  GradientDrawable mask=new GradientDrawable();mask.setColor(Color.WHITE);mask.setCornerRadius(buttonRadius);
  button.setForeground(new RippleDrawable(ColorStateList.valueOf(context.getColor(R.color.ui_ripple)),null,mask));
  button.setMinimumHeight(minTouch);button.setMinHeight(minTouch);button.setStateListAnimator(null);button.setElevation(0);
 }
 void icon(Button button,int resource){
  android.graphics.drawable.Drawable d=context.getDrawable(resource);
  if(d!=null){d=d.mutate();d.setBounds(0,0,iconSize,iconSize);button.setCompoundDrawablesRelative(d,null,null,null);button.setCompoundDrawablePadding(spaceSm);}
 }
}
