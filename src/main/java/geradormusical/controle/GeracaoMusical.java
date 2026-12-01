package geradormusical.controle;

import javax.sound.midi.Sequence;


public class GeracaoMusical {
    private final Sequence sequencia;

    public GeracaoMusical(Sequence sequencia){
    if(sequencia == null){
        throw new IllegalArgumentException("Sequência é obrigatória.");
    }
    this.sequencia = sequencia;
}

public Sequence getSequencia(){
    return sequencia;
}

}
