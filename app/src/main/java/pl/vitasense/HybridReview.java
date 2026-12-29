package pl.vitasense;
import android.content.*;import android.graphics.*;import java.util.*;
public class HybridReview {
 static final ArrayList<Integer>[] events=new ArrayList[]{new ArrayList<Integer>(),new ArrayList<Integer>()}; static void reset(){Intelligence.reset();events[0].clear();events[1].clear();traces=new float[][]{new float[0],new float[0]};} static String fusion(){int j=0,n=0;ArrayList<Integer> matched=new ArrayList<>();for(int a:events[0]){while(j<events[1].size()&&events[1].get(j)<a-6)j++;if(j<events[1].size()&&Math.abs(events[1].get(j)-a)<=6){matched.add(a);j++;n++;}}return "Fusion SCG/GCG: "+n+" wspólnych impulsów (±120 ms); SCG "+events[0].size()+", GCG "+events[1].size()+". Wspólny ruch nie potwierdza tętna.";} static volatile float[][] traces={new float[0],new float[0]};
 static String analyze(Context c,int k,ArrayList<Double> x,int fs){
 ProSignal.Filter h=new ProSignal.Filter(fs,5,true),l=new ProSignal.Filter(fs,15,false);ArrayList<Double> env=new ArrayList<>();double sum=0;int n=0,bin=fs/50;boolean ok=true;
 for(double v:x){if(!Double.isFinite(v)){ok=false;h.reset();l.reset();}else{double y=l.add(h.add(v));sum+=y*y;}if(++n==bin){env.add(ok?Math.sqrt(sum/bin):Double.NaN);n=0;sum=0;ok=true;}}
 float[] trace=new float[Math.min(500,env.size())];for(int i=0;i<trace.length;i++)trace[i]=env.get(env.size()-trace.length+i).floatValue();float[][] copy=traces.clone();copy[k]=trace;traces=copy;
 ArrayList<Integer> peaks=new ArrayList<>();double floor=0,dev=0;int last=-100;for(int i=1;i+1<env.size();i++){double v=env.get(i);if(!Double.isFinite(v)){floor=dev=0;last=i;continue;}if(i==1||floor==0)floor=v;double threshold=floor+2.5*dev;floor+=.02*(v-floor);dev+=.02*(Math.abs(v-floor)-dev);if(i>100&&i-last>=20&&v>threshold&&v>=env.get(i-1)&&v>env.get(i+1)){peaks.add(i);last=i;}}
 peaks=adaptive(env,peaks); events[k]=peaks;ArrayList<Double> intervals=new ArrayList<>();for(int i=1;i<peaks.size();i++){int d=peaks.get(i)-peaks.get(i-1);if(d>=20&&d<=75)intervals.add(d*20.0);}Collections.sort(intervals);double med=intervals.isEmpty()?0:intervals.get(intervals.size()/2);int agree=0;for(double v:intervals)if(Math.abs(v-med)<=med*.15)agree++;String spectral=UltraSignal.report(env);int rate=0;try{rate=Integer.parseInt(spectral.split("/")[0]);}catch(Exception ignored){}boolean valid=rate>0&&intervals.size()>=10&&agree>=.7*(peaks.size()-1)&&med>0&&Math.abs(60000/med-rate)<=rate*.15;
 c.getSharedPreferences("comparison",0).edit().putInt("rate"+k,valid?rate:0).putLong("time"+k,System.currentTimeMillis()).apply();
 return Intelligence.analyze(k,env,peaks)+"\n"+"PCA impulsy mechaniczne: "+peaks.size()+"; mediana odstępów "+Math.round(med)+" ms; zgodne odstępy "+agree+"/"+Math.max(0,peaks.size()-1)+"\n"+(valid?"Zgodna okresowość mechaniczna: "+rate+"/min (nie tętno)":"Brak potwierdzenia okresowości impulsami");}
 static ArrayList<Integer> adaptive(ArrayList<Double> env,ArrayList<Integer> original){
 ArrayList<Double> values=new ArrayList<>(); for(double v:env)if(Double.isFinite(v))values.add(v);
 if(values.size()<500)return original; Collections.sort(values);
 double floor=values.get(values.size()/2), high=values.get(values.size()*9/10);
 if(high<=floor)return original;
 ArrayList<Integer> out=new ArrayList<>();
 for(int i=1;i+1<env.size();i++){double v=env.get(i);if(!Double.isFinite(v)||v<floor+.35*(high-floor)||v<env.get(i-1)||v<=env.get(i+1))continue;
 if(!out.isEmpty()&&i-out.get(out.size()-1)<20){int j=out.get(out.size()-1);if(v>env.get(j))out.set(out.size()-1,i);}else out.add(i);}
 return out.size()>=10?out:original;
 }
 static String compare(Context c,int bpm){android.content.SharedPreferences p=c.getSharedPreferences("comparison",0);String s="\nPorównanie osobnych pomiarów (nie jednoczesnych):";for(int k=0;k<2;k++){int r=p.getInt("rate"+k,0);long age=System.currentTimeMillis()-p.getLong("time"+k,0);s+="\n"+(k==0?"SCG":"GCG")+": "+(bpm>0&&r>0&&age>=0&&age<300000?r+"/min; różnica względem PPG "+Math.abs(r-bpm)+"/min":"brak porównywalnego wyniku z ostatnich 5 min");}return s;}
 static void draw(Canvas c,Paint p,float[] x,float left,float top,float width,float height){float max=0;for(float v:x)if(Float.isFinite(v))max=Math.max(max,v);if(max<=0||x.length<2)return;for(int i=1;i<x.length;i++)if(Float.isFinite(x[i])&&Float.isFinite(x[i-1]))c.drawLine(left+(i-1)*width/(x.length-1),top+height*(1-x[i-1]/max),left+i*width/(x.length-1),top+height*(1-x[i]/max),p);}
}