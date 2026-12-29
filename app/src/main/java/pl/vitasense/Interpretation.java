package pl.vitasense;
public class Interpretation {
 static String audio(String mode,String result,double rms,int quiet){
 if(mode.equals("test"))return rms<0.0002?"Mikrofon zarejestrował bardzo mało dźwięku. Sprawdź źródło audio i odsłuch surowego nagrania.":"Mikrofon zarejestrował dźwięk. Odsłuchaj nagranie, aby sprawdzić, czy słychać głos.";
 if(mode.equals("noc"))return "Raport pokazuje zmiany głośności w nocy. Ciche fragmenty nie oznaczają bezdechu, a głośne nie potwierdzają chrapania. Nie można ocenić jakości snu ani oddychania na tej podstawie.";
 if(!result.contains("Dominująca okresowość"))return "Nie udało się wiarygodnie wykryć powtarzalnego dźwięku. Nie oznacza to zatrzymania ani choroby "+(mode.equals("serce")?"serca":"układu oddechowego")+". Popraw położenie mikrofonu i powtórz pomiar.";
 if(mode.equals("serce"))return "W nagraniu wykryto powtarzający się dźwięk. Może pochodzić od serca lub ruchu. To nie jest potwierdzone tętno. Porównaj z pulsoksymetrem lub ręcznym pomiarem pulsu.";
 return "W nagraniu wykryto powtarzający się dźwięk, który może odpowiadać oddechom. Policz oddechy ręcznie przez pełną minutę. Wynik nie ocenia wydolności płuc ani nie wyklucza choroby.";
 }
}