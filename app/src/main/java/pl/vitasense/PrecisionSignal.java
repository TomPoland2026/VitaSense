package pl.vitasense;
import java.util.*;
public class PrecisionSignal {
 static class Result {double rate,ratio;int windows;String report(){return windows<2?"za mało czystych okien":String.format(Locale.US,"%.1f/min; stosunek piku do mediany %.1f; okna %d (nie tętno)",rate,ratio,windows);}}
 static Result welch(ArrayList<Double>[] axes,int fs,double lo,double hi){
 int n=axes[0].size(),bin=fs/50;ArrayList<Double> env=new ArrayList<>();ProSignal.Filter[] h=new ProSignal.Filter[3],l=new ProSignal.Filter[3];for(int a=0;a<3;a++){h[a]=new ProSignal.Filter(fs,lo,true);l[a]=new ProSignal.Filter(fs,hi,false);}
 double sum=0;boolean good=true;for(int i=0;i<n;i++){if(!ProSignal.valid(axes,i)){good=false;for(int a=0;a<3;a++){h[a].reset();l[a].reset();}}else for(int a=0;a<3;a++){double v=l[a].add(h[a].add(axes[a].get(i)));sum+=v*v;}if((i+1)%bin==0){env.add(good?Math.sqrt(sum/(3*bin)):Double.NaN);sum=0;good=true;}}
 Result r=new Result();int len=1000;double[] power=new double[38];for(int start=0;start+len<=env.size();start+=500){double mean=0;boolean valid=true;for(int i=0;i<len;i++){double v=env.get(start+i);if(!Double.isFinite(v)){valid=false;break;}mean+=v/len;}if(!valid)continue;r.windows++;for(int k=0;k<power.length;k++){double re=0,im=0;int f=k+13;for(int i=0;i<len;i++){double v=(env.get(start+i)-mean)*(.5-.5*Math.cos(2*Math.PI*i/(len-1)));double w=2*Math.PI*f*i/len;re+=v*Math.cos(w);im+=v*Math.sin(w);}power[k]+=re*re+im*im;}}
 int best=0;for(int k=1;k<power.length;k++)if(power[k]>power[best])best=k;double[] sorted=power.clone();Arrays.sort(sorted);r.ratio=power[best]/Math.max(1e-30,sorted[sorted.length/2]);r.rate=(best+13)*3;if(power[best]<=1e-25||r.ratio<3)r.windows=0;return r;}
 static String report(ArrayList<Double>[] axes,int fs){Result a=welch(axes,fs,5,15),b=welch(axes,fs,15,35);return "Welch 20 s / 50% overlap, XYZ RMS:\n5–15 Hz: "+a.report()+"\n15–35 Hz: "+b.report();}
}
