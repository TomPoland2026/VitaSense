package pl.vitasense;
import java.util.*;
public class Intelligence {
 static ArrayList<Double>[] env=new ArrayList[2];
 static void reset(){env=new ArrayList[2];}
 static String analyze(int k,ArrayList<Double> x,ArrayList<Integer> peaks){
 env[k]=new ArrayList<>(x); double[] avg=new double[21];int n=0;ArrayList<double[]> segments=new ArrayList<>();
 for(int p:peaks){if(p<10||p+10>=x.size())continue;double[] a=new double[21];double m=0;boolean ok=true;for(int i=0;i<21;i++){a[i]=x.get(p-10+i);if(!Double.isFinite(a[i]))ok=false;m+=a[i]/21;}if(!ok)continue;double q=0;for(int i=0;i<21;i++){a[i]-=m;q+=a[i]*a[i];}if(q<1e-20)continue;for(int i=0;i<21;i++){a[i]/=Math.sqrt(q);avg[i]+=a[i];}segments.add(a);n++;}
 if(n<3)return "Template: za mało impulsów";double q=0;for(double v:avg)q+=v*v;double score=0;for(double[] a:segments)for(int i=0;i<21;i++)score+=a[i]*avg[i]/Math.sqrt(Math.max(q,1e-20));return String.format(Locale.US,"Ensemble: %d impulsów; podobieństwo do wspólnego wzorca %.2f (wewnętrzne, nie walidacja)",n,score/n);}
 static String fusion(){if(env[0]==null||env[1]==null)return "Intelligence: brak danych";int n=Math.min(env[0].size(),env[1].size());double best=-2;int lag=0;for(int d=-10;d<=10;d++){double a=0,b=0,aa=0,bb=0,ab=0;int c=0;for(int i=10;i<n-10;i++){double x=env[0].get(i),y=env[1].get(i+d);if(!Double.isFinite(x)||!Double.isFinite(y))continue;a+=x;b+=y;aa+=x*x;bb+=y*y;ab+=x*y;c++;}double den=Math.sqrt(Math.max(0,(aa-a*a/Math.max(1,c))*(bb-b*b/Math.max(1,c))));if(c>=500&&den>0){double v=(ab-a*b/c)/den;if(v>best){best=v;lag=d;}}}
 double max=-1,rate=0;int windows=0;double[] xx=new double[38],yy=new double[38],re=new double[38],im=new double[38];for(int s=0;s+500<=n;s+=250){double a=0,b=0;boolean ok=true;for(int i=0;i<500;i++){double x=env[0].get(s+i),y=env[1].get(s+i);if(!Double.isFinite(x)||!Double.isFinite(y)){ok=false;break;}a+=x/500;b+=y/500;}if(!ok)continue;windows++;for(int k=0;k<38;k++){double ar=0,ai=0,br=0,bi=0;for(int i=0;i<500;i++){double w=.5-.5*Math.cos(2*Math.PI*i/499),p=2*Math.PI*(k+13)*i/1000;double x=(env[0].get(s+i)-a)*w,y=(env[1].get(s+i)-b)*w;ar+=x*Math.cos(p);ai+=x*Math.sin(p);br+=y*Math.cos(p);bi+=y*Math.sin(p);}xx[k]+=ar*ar+ai*ai;yy[k]+=br*br+bi*bi;re[k]+=ar*br+ai*bi;im[k]+=ai*br-ar*bi;}}
 if(windows>=3){int peak=0;for(int k=1;k<38;k++)if(xx[k]*yy[k]>xx[peak]*yy[peak])peak=k;max=(re[peak]*re[peak]+im[peak]*im[peak])/Math.max(1e-30,xx[peak]*yy[peak]);rate=(peak+13)*3;}
 String adaptive=adaptiveEstimate();
 return adaptive+"\n"+(best<-1?"Korelacja: brak danych":String.format(Locale.US,"Korelacja SCG/GCG %.2f; przesunięcie %d ms",best,lag*20))+"\n"+(max<0?"Koherencja: za mało okien":String.format(Locale.US,"Koherencja przy wspólnym piku %.0f/min: %.2f; okna %d (nie tętno)",rate,max,windows));}
 static String adaptiveEstimate(){
 if(env[0]==null||env[1]==null)return "Szacowane tętno: brak danych";
 int n=Math.min(env[0].size(),env[1].size()),len=1000,step=500; double[][] power=new double[2][81]; int windows=0;
 for(int start=0;start+len<=n;start+=step){double[][] v=new double[2][len];boolean ok=true;for(int k=0;k<2;k++){double mean=0;for(int i=0;i<len;i++){double x=env[k].get(start+i);if(!Double.isFinite(x)){ok=false;break;}v[k][i]=x;mean+=x/len;}if(!ok)break;double energy=0;for(int i=0;i<len;i++){v[k][i]=(v[k][i]-mean)*(.5-.5*Math.cos(2*Math.PI*i/(len-1)));energy+=v[k][i]*v[k][i];}if(energy<1e-20){ok=false;break;}for(int i=0;i<len;i++)v[k][i]/=Math.sqrt(energy);}if(!ok)continue;windows++;for(int b=0;b<81;b++){double f=(40+b*2)/60.0;for(int k=0;k<2;k++){double re=0,im=0;for(int i=0;i<len;i++){double a=2*Math.PI*f*i/50;re+=v[k][i]*Math.cos(a);im+=v[k][i]*Math.sin(a);}power[k][b]+=re*re+im*im;}}}
 if(windows<2)return "Szacowane tętno: brak wiarygodnych okien (jakość niska)";int[] peak={0,0};double[] sum={0,0};for(int k=0;k<2;k++)for(int b=0;b<81;b++){sum[k]+=power[k][b];if(power[k][b]>power[k][peak[k]])peak[k]=b;}
 if(Math.abs(peak[0]-peak[1])>3||power[0][peak[0]]<sum[0]*.05||power[1][peak[1]]<sum[1]*.05)return "Szacowane tętno: brak zgodnego piku SCG/GCG (jakość niska)";
 return "Szacowane tętno: "+(40+peak[0]+peak[1])+" BPM (niepotwierdzone; jakość niezwalidowana). Welch 20 s / 50%: "+windows+" wspólnych okien. Ruch może naśladować rytm serca.";
 }
}
