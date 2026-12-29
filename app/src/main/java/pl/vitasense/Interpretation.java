package pl.vitasense;
public class Interpretation {
 static String simple(String mode,String result){
 boolean heart=mode.equals("serce")||mode.equals("hybrid");
 if(!heart&&!mode.equals("oddech"))return "";
 String label=heart?"Tętno":"Oddech";
 String advice=heart?"Porównaj z pulsoksymetrem lub ręcznym pomiarem pulsu.":"Policz oddechy przez pełną minutę.";
 String limit=heart?"Nie można ocenić zdrowia serca ani wykluczyć arytmii.":"Nie można ocenić zdrowia płuc.";
 java.util.regex.Matcher m=java.util.regex.Pattern.compile("Dominująca okresowość dźwięku: ([0-9]+)/min").matcher(result);
 if(!m.find()){
 if(mode.equals("hybrid")){
 java.util.regex.Matcher p=java.util.regex.Pattern.compile("PCA impulsy mechaniczne: ([0-9]+); mediana odstępów ([0-9]+) ms; zgodne odstępy ([0-9]+)/([0-9]+)").matcher(result);
 double[] rates=new double[2]; int count=0;
 while(p.find()&&count<2){int ms=Integer.parseInt(p.group(2)); int good=Integer.parseInt(p.group(3)); int total=Integer.parseInt(p.group(4)); if(ms<300||ms>2000||total<20||good<10||good>total)break; rates[count++]=60000.0/ms;}
 if(count==2&&Math.abs(rates[0]-rates[1])<=5){
 int low=(int)Math.round(Math.min(rates[0],rates[1])),high=(int)Math.round(Math.max(rates[0],rates[1]));
 return "Tętno: niepotwierdzone.\nOrientacyjna częstotliwość impulsów: "+low+"–"+high+"/min (możliwe tętno lub ruch).\nSCG: "+String.format(java.util.Locale.US,"%.1f",rates[0])+"/min; GCG: "+String.format(java.util.Locale.US,"%.1f",rates[1])+"/min.\nJakość: niska; zgodność czujników nie potwierdza rytmu serca.\n"+limit+" "+advice;
 }
 }
 return label+": nie ustalono.\nJakość: niewystarczająca.\n"+limit+" "+advice;
 }
 int n=Integer.parseInt(m.group(1)); int lo=heart?60:12,hi=heart?100:20;
 String range=n<lo?"poniżej":n>hi?"powyżej":"w granicach";
 return label+": możliwe "+n+"/min (niepotwierdzone).\nRytm dźwięku "+range+" typowego zakresu spoczynkowego dorosłych ("+lo+"–"+hi+"/min), jeśli odpowiada rzeczywistemu pomiarowi.\n"+limit+" "+advice;
 }
 static String audio(String mode,String result,double rms,int quiet){
 if(mode.equals("test"))return rms<0.0002?"Mikrofon zarejestrował bardzo mało dźwięku. Sprawdź źródło audio i odsłuch surowego nagrania.":"Mikrofon zarejestrował dźwięk. Odsłuchaj nagranie, aby sprawdzić, czy słychać głos.";
 if(mode.equals("noc"))return "Raport pokazuje zmiany głośności w nocy. Ciche fragmenty nie oznaczają bezdechu, a głośne nie potwierdzają chrapania. Nie można ocenić jakości snu ani oddychania na tej podstawie.";
 if(!result.contains("Dominująca okresowość"))return "Nie udało się wiarygodnie wykryć powtarzalnego dźwięku. Nie oznacza to zatrzymania ani choroby "+(mode.equals("serce")?"serca":"układu oddechowego")+". Popraw położenie mikrofonu i powtórz pomiar.";
 if(mode.equals("serce"))return "W nagraniu wykryto powtarzający się dźwięk. Może pochodzić od serca lub ruchu. To nie jest potwierdzone tętno. Porównaj z pulsoksymetrem lub ręcznym pomiarem pulsu.";
 return "W nagraniu wykryto powtarzający się dźwięk, który może odpowiadać oddechom. Policz oddechy ręcznie przez pełną minutę. Wynik nie ocenia wydolności płuc ani nie wyklucza choroby.";
 }
}