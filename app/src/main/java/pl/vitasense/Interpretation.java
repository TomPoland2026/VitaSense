package pl.vitasense;
public class Interpretation {
 static String simple(String mode,String result){
 boolean heart=mode.equals("serce")||mode.equals("hybrid");
 if(!heart&&!mode.equals("oddech"))return "";
 String label=heart?"Tętno":"Oddech";
 String advice=heart?"Porównaj z pulsoksymetrem lub ręcznym pomiarem pulsu.":"Policz oddechy przez pełną minutę.";
 String limit=heart?"Nie można ocenić zdrowia serca ani wykluczyć arytmii.":"Nie można ocenić zdrowia płuc.";
 java.util.regex.Matcher m=java.util.regex.Pattern.compile("Dominująca okresowość dźwięku: ([0-9]+)/min").matcher(result);
 if(!m.find())return label+": nie ustalono.\nJakość: niewystarczająca.\n"+limit+" "+advice;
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