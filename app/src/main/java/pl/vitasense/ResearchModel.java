package pl.vitasense;
import android.content.Context;
import org.json.*;
import java.io.*;
public class ResearchModel {
 private final double[] power=new double[513]; private final double[] buf=new double[1024]; private int pos=0,frames=0;
 public void add(short[] b,int n){for(int i=0;i<n;i++){buf[pos++]=b[i];if(pos==1024){double mean=0;for(double v:buf)mean+=v/1024;for(int k=0;k<=115;k++){double re=0,im=0;for(int j=0;j<1024;j++){double v=(buf[j]-mean)*(.5-.5*Math.cos(2*Math.PI*j/1024));double a=2*Math.PI*k*j/1024;re+=v*Math.cos(a);im+=v*Math.sin(a);}power[k]+=re*re+im*im;}frames++;pos=0;}}}
 public String describe(Context c){return "Analiza AI: model badawczy nie jest zwalidowany dla mikrofonu telefonu. Wynik klasyfikacji pozostaje ukryty do czasu walidacji.";}
 public boolean available(Context c){try(InputStream in=c.getAssets().open("model.json")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);JSONObject j=new JSONObject(out.toString("UTF-8"));return j.getJSONArray("coef").length()==6;}catch(Exception e){return false;}}
}