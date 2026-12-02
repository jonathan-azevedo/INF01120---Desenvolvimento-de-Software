package geradormusical.modelo;

public final class Instrumento{
 public static final int MINIMO = 0;
 public static final int MAXIMO = 127;

 private final int valor_instrumento;


public Instrumento(int valor_instrumento) {
 if (valor_instrumento< MINIMO ||  valor_instrumento > MAXIMO){
   throw new IllegalArgumentException(" o instrumento deve estar entre " + MINIMO + " e " + MAXIMO + ".");
 }
 this.valor_instrumento = valor_instrumento;
}

public int getValor_Instrumento(){
 return valor_instrumento;
}

}