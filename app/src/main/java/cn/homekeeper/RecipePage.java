package cn.homekeeper;

import android.app.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

/** Sends food names only after the user chooses the online mode. */
final class RecipePage {
 static void open(MainActivity a){new AlertDialog.Builder(a).setTitle("今天吃什么？").setMessage("DeepSeek 推荐会把当前有库存的食品名称发送到电脑本机代理及 DeepSeek，可能产生费用。它不知道食物实际状态或你的过敏情况。") .setNegativeButton("本地菜谱",(d,w)->show(a,false)).setPositiveButton("DeepSeek 推荐",(d,w)->show(a,true)).show();}
 static void show(MainActivity a,boolean useAI){
  ArrayList<String> foods=new ArrayList<>();for(int i=0;i<a.items.length();i++){JSONObject o=a.items.optJSONObject(i);String name=a.s(o,"name").trim();if(a.n(o,"qty")>0&&a.inventoryKind(o).equals("食品")&&!name.isEmpty()&&!foods.contains(name)&&foods.size()<40)foods.add(name);}
  Dialog d=new Dialog(a);LinearLayout shell=a.column();shell.setPadding(a.dp(18),a.dp(14),a.dp(18),a.dp(14));shell.setBackground(a.glass(0xffeef6eb,22));a.label(shell,"今天吃什么？",24,a.ink,true);a.label(shell,"依据当前库存提出建议，不判断食材是否安全；请结合过敏情况核对。",13,0xff53675d,false);
  ScrollView scroll=new ScrollView(a);LinearLayout content=a.column();scroll.addView(content);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));shell.addView(a.button("关闭",d::dismiss));d.setContentView(shell);d.show();Window w=d.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(a.getResources().getDisplayMetrics().widthPixels-a.dp(24),(int)(a.getResources().getDisplayMetrics().heightPixels*.82f));}
  if(foods.isEmpty()){a.label(content,"当前没有可用于推荐的食材，先添加一些吧。",16,a.green,true);return;}
  if(!useAI){local(a,content,foods,"");return;}
  LinearLayout loading=new LinearLayout(a);loading.setGravity(Gravity.CENTER_VERTICAL);loading.setPadding(0,a.dp(16),0,a.dp(16));ProgressBar spinner=new ProgressBar(a,null,android.R.attr.progressBarStyleSmall);spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(a.ui.primary));spinner.setContentDescription("正在生成菜品建议");loading.addView(spinner,new LinearLayout.LayoutParams(a.dp(24),a.dp(24)));TextView loadingText=a.text("正在根据食材生成建议…",15,a.green);loadingText.setPadding(a.dp(12),0,0,0);loading.addView(loadingText);content.addView(loading);JSONArray request=new JSONArray();for(String name:foods)request.put(name);
  new Thread(()->{try{JSONObject result=DeepSeekClient.recipes(request);JSONArray recipes=result.getJSONArray("recipes");a.runOnUiThread(()->{if(!d.isShowing()||a.isFinishing()||a.isDestroyed())return;content.removeAllViews();a.label(content,"DeepSeek 建议 · 请自行核对",14,a.green,true);for(int i=0;i<recipes.length();i++){JSONObject recipe=recipes.optJSONObject(i);if(recipe==null)continue;JSONArray ingredients=recipe.optJSONArray("ingredients");if(ingredients==null)continue;ArrayList<String> have=new ArrayList<>(),missing=new ArrayList<>();for(int j=0;j<ingredients.length();j++){String ingredient=ingredients.optString(j,"");if(ingredient.isEmpty())continue;(foods.contains(ingredient)?have:missing).add(ingredient);}render(a,content,recipe.optString("title","菜品"),have,missing,recipe.optString("method",""));}});}catch(Exception e){a.runOnUiThread(()->{if(!d.isShowing()||a.isFinishing()||a.isDestroyed())return;local(a,content,foods,"DeepSeek 暂不可用，已切换本地菜谱。请检查模拟器代理、密钥与网络。");});}}).start();
 }
 static void local(MainActivity a,LinearLayout host,List<String> foods,String notice){host.removeAllViews();if(!notice.isEmpty())a.label(host,notice,13,a.green,false);a.label(host,"本地菜谱建议",15,a.green,true);List<RecipeSuggestions.Match> found=RecipeSuggestions.rank(foods);if(found.isEmpty()){a.label(host,"暂未找到匹配的本地菜谱，可添加更多食材。",15,a.ink,false);return;}for(RecipeSuggestions.Match m:found)render(a,host,m.recipe.title,m.have,m.missing,m.recipe.method);}
 static void render(MainActivity a,LinearLayout host,String title,List<String> have,List<String> missing,String method){LinearLayout card=a.panel();a.label(card,title,19,a.ink,true);a.label(card,"家里有："+(have.isEmpty()?"未匹配到":android.text.TextUtils.join("、",have)),13,a.green,true);a.label(card,"还需确认："+(missing.isEmpty()?"食材均已匹配，数量请核对":android.text.TextUtils.join("、",missing)),13,0xff53675d,false);a.label(card,method,14,a.ink,false);host.addView(card);}
 private RecipePage(){}
}
