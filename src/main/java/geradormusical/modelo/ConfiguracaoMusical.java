package geradormusical.modelo;
import java.util.Arrays;

public class ConfiguracaoMusical {
    public static final int QUANTIDADE_VOZES = 4;
    public static final int BPM_MINIMO = Bpm.MINIMO;
    public static final int BPM_MAXIMO = Bpm.MAXIMO;

    public static final int INSTRUMENTO_MINIMO = Instrumento.MINIMO;
    public static final int INSTRUMENTO_MAXIMO = Instrumento.MAXIMO;

    public static final int VOLUME_MINIMO = Volume.MINIMO;
    public static final int VOLUME_MAXIMO = Volume.MAXIMO;

    public static final int OITAVA_MINIMA = Oitava.MINIMO;
    public static final int OITAVA_MAXIMA = Oitava.MAXIMO;

    private final Bpm bpm;
    private final Instrumento[] instrumentos;
    private final Oitava[] oitavas;
    private final Volume[] volumes;

    public ConfiguracaoMusical(Bpm bpm, Instrumento[] instrumentos, Oitava[] oitavas,  Volume[] volumes) {
       if (bpm == null) {
        throw new IllegalArgumentException("Informe o Bpm.");
       }

        this.bpm = bpm;
        this.instrumentos = validarInstrumentos(instrumentos);
        this.oitavas = validarOitavas(oitavas);
        this.volumes = validarVolumes(volumes);
    }

     public static ConfiguracaoMusical configuracaoPadrao(){
        Bpm bpm = new Bpm(120);
        Instrumento[] instrumentos = {new Instrumento(6), new Instrumento(20), new Instrumento(0), new Instrumento(70)};
        Oitava[] oitavas = {new Oitava(6), new Oitava(5), new Oitava(4), new Oitava(3)};
        Volume[] volumes = { new Volume(100), new Volume(80), new Volume(60), new Volume(40)};

        return new ConfiguracaoMusical(bpm, instrumentos, oitavas, volumes);
     }

     public int getBpm() {
        return bpm.getValor_Bpm();
     }

     public int getInstrumento(int voz){
        validarVoz(voz);
        return instrumentos[voz].getValor_Instrumento();
     }

     public int getOitava(int voz){
        validarVoz(voz);
        return oitavas[voz].getValor_Oitava();
     }

     public int getVolume(int voz){
        validarVoz(voz);
        return volumes[voz].getValor();
     }

     private static Instrumento[] validarInstrumentos(Instrumento[] instrumentos){
        if(instrumentos== null || instrumentos.length != QUANTIDADE_VOZES){
            throw new IllegalArgumentException("Informe quatro instrumentos.");
        }
        for (int i = 0; i < instrumentos.length; i++){
            if(instrumentos[i] == null){
              throw new IllegalArgumentException("cada voz deve ter seu instrumento");  
            }
        }
        return Arrays.copyOf(instrumentos, instrumentos.length);
    } 

    private static Oitava[] validarOitavas(Oitava[] oitavas){
        if(oitavas == null || oitavas.length != QUANTIDADE_VOZES){
            throw new IllegalArgumentException("Informe quatro oitavas.");
        }
        for (int i = 0; i < oitavas.length; i++){
            if(oitavas[i] == null){
              throw new IllegalArgumentException("cada voz deve ter sua oitava");  
            }
        }
        return Arrays.copyOf(oitavas, oitavas.length);
    }


    private static Volume[] validarVolumes(Volume[] volumes){
        if(volumes == null || volumes.length != QUANTIDADE_VOZES){
            throw new IllegalArgumentException("Informe quatro volumes.");
        }
        for (int i = 0; i < volumes.length; i++){
            if(volumes[i] == null){
              throw new IllegalArgumentException("cada voz deve ter seu volume");  
            }
        }
        return Arrays.copyOf(volumes, volumes.length);
    }
     
    private static void validarVoz(int voz) {
        validarIntervalo("Voz", voz, 0, QUANTIDADE_VOZES - 1);
    }

    public static void validarIntervalo(String nome, int valor, int minimo, int maximo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(nome + " deve estar entre " + minimo + " e " + maximo + ". Recebido: " + valor + ".");
        }
    }
}
