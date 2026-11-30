package cn.homekeeper;

import android.app.*;
import android.content.*;
import android.speech.RecognizerIntent;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;

final class InputWorkflows {
 static void speak(MainActivity a){try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"zh-CN");a.startActivityForResult(i,45);}catch(Exception e){a.toast("当前设备语音识别不可用，请输入文字");text(a);}}
 static void text(MainActivity a){EditText input=new EditText(a);input.setHint("例如：2个番茄和1盒牛奶");new AlertDialog.Builder(a).setTitle("说一说 / 输入要添加的物品").setView(input).setNegativeButton("取消",null).setNeutralButton("语音输入",(d,w)->speak(a)).setPositiveButton("识别并核对",(d,w)->review(a,input.getText().toString())).show();}
 static void review(MainActivity a,String original){
  List<VoiceAddParser.Entry> entries=VoiceAddParser.parse(original);
  if(entries.isEmpty()){new AlertDialog.Builder(a).setTitle("未识别到完整物品").setMessage("请说出数量、单位和名称，例如：2个番茄。也可手动添加。\n\n原文："+original).setNegativeButton("重新输入",(d,w)->text(a)).setPositiveButton("手动添加",(d,w)->a.editItem(-1)).show();return;}
  LinearLayout form=a.column();form.setPadding(a.dp(18),0,a.dp(18),a.dp(8));a.addText(form,"原文："+original+"\n只处理下列识别项，请核对名称、分类、数量与单位；未识别内容需另行添加。",14,a.ink);TextView error=a.text("",13,a.ui.danger);error.setVisibility(View.GONE);form.addView(error);
  ArrayList<EditText> names=new ArrayList<>(),types=new ArrayList<>(),qty=new ArrayList<>(),units=new ArrayList<>(),dates=new ArrayList<>();
  for(VoiceAddParser.Entry e:entries){a.addText(form,"待确认物品",17,a.green);names.add(a.field(form,"名称",e.name,a.txt));types.add(a.field(form,"分类（食品 / 药品 / 杂物）",initialType(e.name),a.txt));qty.add(a.field(form,"数量",a.num(e.quantity),a.decimal));units.add(a.field(form,"单位",e.unit,a.txt));dates.add(a.field(form,"建议使用日期（可留空，YYYY-MM-DD）",suggest(a,e.name),a.txt));}
  a.addText(form,"常见食材日期按今天购买及冷藏条件估算，仅供安排；改名或分类后请检查日期。药品有效期请另行核对包装；留空无日期提醒。",13,a.green);
  ScrollView scroll=new ScrollView(a);scroll.addView(form);AlertDialog d=new AlertDialog.Builder(a).setTitle("确认添加 "+entries.size()+" 项").setView(scroll).setNegativeButton("取消",null).setPositiveButton("确认添加",null).create();
  d.setOnShowListener(v->d.getButton(-1).setOnClickListener(x->{try{JSONArray pending=new JSONArray();for(int i=0;i<names.size();i++){String name=names.get(i).getText().toString().trim(),type=types.get(i).getText().toString().trim(),unit=units.get(i).getText().toString().trim(),date=dates.get(i).getText().toString().trim();double amount=Double.parseDouble(qty.get(i).getText().toString());if(name.isEmpty()||!(type.equals("食品")||type.equals("药品")||type.equals("杂物"))||unit.isEmpty()||amount<=0||!Double.isFinite(amount))throw new Exception();if(!date.isEmpty()){if(!date.matches("\\d{4}-\\d{2}-\\d{2}"))throw new Exception();a.fmt.parse(date);}if(type.contains("药")&&!date.isEmpty())throw new Exception();JSONObject item=a.obj(name,type,amount,unit,"");item.put("purchased",a.offset(0));if(!date.isEmpty()){item.put("best",date);item.put("storage","冷藏条件待核对");}pending.put(item);}String before=a.items.toString();for(int i=0;i<pending.length();i++)a.items.put(pending.getJSONObject(i));a.save();a.stockChange(before,"语音 / 文字添加："+pending.length()+" 项");d.dismiss();a.tab="库存";a.show();a.toast("已添加 "+pending.length()+" 项；可补充日期");}catch(Exception e){error.setText("请核对名称、分类、单位、数量和日期；药品请留空后核对包装");error.setVisibility(View.VISIBLE);scroll.smoothScrollTo(0,0);}}));d.show();
 }
 static String initialType(String name){if(name.contains("药"))return "药品";for(String s:new String[]{"番茄","鸡胸肉","菠菜","西兰花","黄瓜","玉米","草莓","菜花","牛奶","鸡蛋"})if(s.equals(name))return "食品";return "";}
 static String suggest(MainActivity a,String name){String[] names={"番茄","鸡胸肉","菠菜","西兰花","黄瓜","玉米","草莓","菜花"};int[] ids={10,0,12,11,13,14,16,15};for(int i=0;i<names.length;i++)if(names[i].equals(name))return FoodStorage.suggest(a.offset(0),ids[i]);return "";}
 static void scanPrompt(MainActivity a){new AlertDialog.Builder(a).setTitle("扫码添加商品").setMessage("将调用设备上的兼容扫码应用；识别后可查询 Open Food Facts 食品资料。药品及未收录商品请核对包装并手动填写。查询会发送条码到该服务。") .setNegativeButton("手输条码",(d,w)->barcodeText(a,"")) .setPositiveButton("打开扫码",(d,w)->{try{Intent i=new Intent("com.google.zxing.client.android.SCAN");i.putExtra("SCAN_MODE","PRODUCT_MODE");a.startActivityForResult(i,46);}catch(Exception e){a.toast("未找到兼容扫码应用，请输入条码");barcodeText(a,"");}}).show();}
 static void barcodeText(MainActivity a,String initial){EditText field=new EditText(a);field.setInputType(2);field.setSingleLine();field.setText(initial);field.setHint("输入包装上的商品条码");new AlertDialog.Builder(a).setTitle("查询食品条码").setMessage("将条码发送到 Open Food Facts 查询；它不提供本件商品的有效期。") .setView(field).setNegativeButton("取消",null).setPositiveButton("查询",(d,w)->lookup(a,field.getText().toString().trim())).show();}
 static void lookup(MainActivity a,String code){
  if(!code.matches("[0-9]{8,14}")){a.toast("请输入 8 至 14 位数字条码");barcodeText(a,code);return;}
  a.toast("正在查询食品资料…");new Thread(()->{String name="",message="";try{URL u=new URL("https://world.openfoodfacts.org/api/v2/product/"+code+".json?fields=code,product_name,product_name_zh,quantity");HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setRequestProperty("User-Agent","HomekeeperDemo/1.0 (Android; personal demo)");try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>131072)throw new IOException();}JSONObject result=new JSONObject(out.toString("UTF-8"));JSONObject p=result.optJSONObject("product");if(result.optInt("status")==1&&p!=null){name=p.optString("product_name_zh","").trim();if(name.isEmpty())name=p.optString("product_name","").trim();message=p.optString("quantity","");}}finally{c.disconnect();}}catch(Exception ignored){}final String found=name,extra=message;a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed())return;if(found.isEmpty()){new AlertDialog.Builder(a).setTitle("未查到商品资料").setMessage("可能未收录或网络不可用。可拍包装或手动添加；药品需核对标签。") .setNegativeButton("手动添加",(d,w)->a.editItem(-1)).setPositiveButton("拍包装",(d,w)->a.camera()).show();return;}new AlertDialog.Builder(a).setTitle("查询结果 · 待核对").setMessage("名称："+found+"\n规格："+(extra.isEmpty()?"未提供":extra)+"\n\n来源：Open Food Facts；该商品库为食品资料，可能不准确或不完整。请核对名称、分类和包装有效期。") .setNegativeButton("取消",null).setPositiveButton("核对并入库",(d,w)->{a.useDeepSeek=true;a.aiName=found;a.aiExpiry="";a.aiNameConflict=false;a.aiExpiryConflict=false;a.scannedText="条码 "+code+"\n规格 "+extra;a.editItem(-1);}).show();});}).start();
 }
 private InputWorkflows(){}
}
