package geradormusical.modelo;

public final class Oitava{

 public static final int MINIMO = 0;
 public static final int MAXIMO = 9;

 private final int valor_oitava;

public Oitava(int valor_oitava){
 if (valor_oitava < MINIMO ||  valor_oitava > MAXIMO){
   throw new IllegalArgumentException(" a oitava deve estar entre" + MINIMO + " e " + MAXIMO + ".");
 }
 this.valor_oitava = valor_oitava;
}

public int getValor_Oitava(){
 return valor_oitava;
}

}