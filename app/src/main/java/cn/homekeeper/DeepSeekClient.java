package cn.homekeeper;

import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.json.JSONArray;

/** Only the Android emulator can reach this computer-local proxy at 10.0.2.2. */
final class DeepSeekClient {
 private static final int MAX_IMAGE=6*1024*1024;
 private static final int MAX_RESPONSE=32*1024;
 private static byte[] readBounded(InputStream in,int limit)throws Exception{
  ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
  while((n=in.read(buf))!=-1){if(out.size()+n>limit)throw new IllegalArgumentException("too_large");out.write(buf,0,n);}return out.toByteArray();
 }
 static JSONObject recognize(File image)throws Exception{
  byte[] data;try(InputStream in=new FileInputStream(image)){data=readBounded(in,MAX_IMAGE);}
  if(data.length<3||(data[0]&255)!=255||(data[1]&255)!=216||(data[2]&255)!=255)throw new IllegalArgumentException("invalid_image");
  byte[] request=new JSONObject().put("image_base64",Base64.encodeToString(data,Base64.NO_WRAP)).toString().getBytes(StandardCharsets.UTF_8);
  HttpURLConnection conn=(HttpURLConnection)new URL("http://10.0.2.2:8765/recognize").openConnection();
  try{conn.setRequestMethod("POST");conn.setConnectTimeout(5000);conn.setReadTimeout(70000);conn.setDoOutput(true);conn.setRequestProperty("Content-Type","application/json; charset=utf-8");conn.setFixedLengthStreamingMode(request.length);
   try(OutputStream out=conn.getOutputStream()){out.write(request);}
   if(conn.getResponseCode()!=200)throw new IllegalStateException("proxy_unavailable");
   try(InputStream in=conn.getInputStream()){return new JSONObject(new String(readBounded(in,MAX_RESPONSE),StandardCharsets.UTF_8));}
  }finally{conn.disconnect();}
 }
 static JSONObject recipes(JSONArray ingredients)throws Exception{
  byte[] request=new JSONObject().put("ingredients",ingredients).toString().getBytes(StandardCharsets.UTF_8);
  HttpURLConnection conn=(HttpURLConnection)new URL("http://10.0.2.2:8765/recipes").openConnection();
  try{conn.setRequestMethod("POST");conn.setConnectTimeout(5000);conn.setReadTimeout(70000);conn.setDoOutput(true);conn.setRequestProperty("Content-Type","application/json; charset=utf-8");conn.setFixedLengthStreamingMode(request.length);
   try(OutputStream out=conn.getOutputStream()){out.write(request);}
   if(conn.getResponseCode()!=200)throw new IllegalStateException("proxy_unavailable");
   try(InputStream in=conn.getInputStream()){return new JSONObject(new String(readBounded(in,MAX_RESPONSE),StandardCharsets.UTF_8));}
  }finally{conn.disconnect();}
 }
}
