package geradormusical.modelo;

public final class Volume{
 public static final int MINIMO = 0;
 public static final int MAXIMO = 127;

 private final int valor;

public Volume(int valor){
 if (valor < MINIMO || valor > MAXIMO){
   throw new IllegalArgumentException(" o volume deve estar entre" + MINIMO + " e " + MAXIMO + ".");
 }
 this.valor = valor;
}

public int getValor(){
 return valor;
}

}