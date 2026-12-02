package geradormusical.modelo;

public final class Bpm{
 public static final int MINIMO = 10;
 public static final int MAXIMO = 300;

private final int valor_bpm;

public Bpm(int valor_bpm){
 if ( valor_bpm < MINIMO || valor_bpm > MAXIMO){
   throw new IllegalArgumentException(" o bpm deve estar entre" + MINIMO + " e " + MAXIMO + ".");
 }
 this. valor_bpm =  valor_bpm;
}

public int getValor_Bpm(){
 return valor_bpm;
}

}