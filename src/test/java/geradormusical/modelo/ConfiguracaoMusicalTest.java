package geradormusical.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfiguracaoMusicalTest {

    @Test
    void deveCriarConfiguracaoPadraoDasQuatroVozes() {
        ConfiguracaoMusical configuracao = ConfiguracaoMusical.configuracaoPadrao();

        int[] instrumentosEsperados = {6, 20, 0, 70};
        int[] oitavasEsperadas = {6, 5, 4, 3};
        int[] volumesEsperados = {100, 80, 60, 40};

        assertEquals(120, configuracao.getBpm());
        for (int voz = 0; voz < 4; voz++) {
            assertEquals(instrumentosEsperados[voz], configuracao.getInstrumento(voz));
            assertEquals(oitavasEsperadas[voz], configuracao.getOitava(voz));
            assertEquals(volumesEsperados[voz], configuracao.getVolume(voz));
        }
    }

    @Test
    void deveGuardarOsValoresInformadosParaCadaVoz() {
        int bpm = 90;
        int[] instrumentos = {10, 30, 50, 70};
        int[] oitavas = {3, 4, 5, 6};
        int[] volumes = {20, 40, 60, 80};

           ConfiguracaoMusical configuracao = new ConfiguracaoMusical(
               new Bpm(bpm), criarInstrumentos(instrumentos), criarOitavas(oitavas), criarVolumes(volumes));

        assertEquals(bpm, configuracao.getBpm());
        for (int voz = 0; voz < 4; voz++) {
            assertEquals(instrumentos[voz], configuracao.getInstrumento(voz));
            assertEquals(oitavas[voz], configuracao.getOitava(voz));
            assertEquals(volumes[voz], configuracao.getVolume(voz));
        }
    }

    @Test
    void deveAceitarOsLimitesMinimos() {
        ConfiguracaoMusical configuracao = new ConfiguracaoMusical(new Bpm(ConfiguracaoMusical.BPM_MINIMO), criarInstrumentos(0,0,0,0), criarOitavas(0, 0, 0, 0), criarVolumes(0, 0, 0, 0));

        assertEquals(ConfiguracaoMusical.BPM_MINIMO, configuracao.getBpm());
        for (int voz = 0; voz < 4; voz++) {
            assertEquals(0, configuracao.getInstrumento(voz));
            assertEquals(0, configuracao.getOitava(voz));
            assertEquals(0, configuracao.getVolume(voz));
        }
    }

    @Test
    void deveAceitarOsLimitesMaximos() {
        ConfiguracaoMusical configuracao = new ConfiguracaoMusical( new Bpm(ConfiguracaoMusical.BPM_MAXIMO),criarInstrumentos(127,127,127,127),criarOitavas(9, 9, 9, 9), criarVolumes(127, 127, 127, 127));

        assertEquals(ConfiguracaoMusical.BPM_MAXIMO, configuracao.getBpm());
        for (int voz = 0; voz < 4; voz++) {
            assertEquals(127, configuracao.getInstrumento(voz));
            assertEquals(9, configuracao.getOitava(voz));
            assertEquals(127, configuracao.getVolume(voz));
        }
    }

    @Test
    void deveRejeitarBpmAbaixoDoMinimo() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoMusical( new Bpm(ConfiguracaoMusical.BPM_MINIMO - 1), criarInstrumentos(0,0,0,0),criarOitavas(0, 0, 0, 0), criarVolumes(0, 0, 0, 0)));
    }

    @Test
    void deveRejeitarBpmAcimaDoMaximo() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoMusical( new Bpm(ConfiguracaoMusical.BPM_MAXIMO + 1), criarInstrumentos(0,0,0,0), criarOitavas(0, 0, 0, 0), criarVolumes(0, 0, 0, 0)));
    }

    @Test
    void deveRejeitarVetoresNulos() {
          assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoMusical(
               new Bpm( 120), null, criarOitavas(0, 0, 0, 0), criarVolumes(0, 0, 0, 0)));
          assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoMusical(
                new Bpm( 120), criarInstrumentos(0,0,0,0), null, criarVolumes(0, 0, 0, 0)));
          assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoMusical(
                new Bpm( 120), criarInstrumentos(0,0,0,0), criarOitavas(0, 0, 0, 0), null));
    }

    @Test
    void deveRejeitarVetoresQueNaoTenhamQuatroPosicoes() {
        int[] tamanhosInvalidos = {0, 3, 5};

        for (int tamanho : tamanhosInvalidos) {
            assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoMusical( new Bpm(120), criarInstrumentos(new int[tamanho]), criarOitavas(0, 0, 0, 0), criarVolumes(0, 0, 0, 0)));
            assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoMusical(
                    new Bpm( 120), criarInstrumentos(0,0,0,0), criarOitavas(new int[tamanho]), criarVolumes(0, 0, 0, 0)));
            assertThrows(IllegalArgumentException.class, () -> new ConfiguracaoMusical(
                   new Bpm( 120), criarInstrumentos(0,0,0,0), criarOitavas(0, 0, 0, 0), criarVolumes(new int[tamanho])));
        }
    }

    @Test
    void deveRejeitarInstrumentosForaDoIntervalo() {
     int[] valoresInvalidos = {-1, 128};

      for (int valor : valoresInvalidos) {
        assertThrows(IllegalArgumentException.class, () -> new Instrumento(valor));
    }

    }

    @Test
    void deveRejeitarOitavasForaDoIntervalo() {
        int[] valoresInvalidos = {-1, 10};

        for (int valor : valoresInvalidos) {
            assertThrows(IllegalArgumentException.class, () -> new Oitava(valor));
        }
    }

    @Test
    void deveRejeitarVolumesForaDoIntervalo() {
        int[] valoresInvalidos = {-1, 128};

        for (int valor : valoresInvalidos) {
            assertThrows(IllegalArgumentException.class, () -> new Volume(valor));
        }
    }

    @Test
    void alterarVetoresOriginaisNaoDeveAlterarAConfiguracao() {
        Instrumento[] instrumentos = criarInstrumentos(6, 20, 0, 70);
        Oitava[] oitavas = criarOitavas(6, 5, 4, 3);
        Volume[] volumes = criarVolumes(100, 80, 60, 40);

        ConfiguracaoMusical configuracao = new ConfiguracaoMusical( new Bpm(120), instrumentos, oitavas, volumes);

        instrumentos[0] = new Instrumento(50);
        oitavas[0] = new Oitava(2);
        volumes[0] = new Volume(10);

        assertEquals(6, configuracao.getInstrumento(0));
        assertEquals(6, configuracao.getOitava(0));
        assertEquals(100, configuracao.getVolume(0));
}

    @Test
    void deveRejeitarIndicesDeVozInvalidosEmTodosOsGetters() {
        ConfiguracaoMusical configuracao = ConfiguracaoMusical.configuracaoPadrao();
        int[] vozesInvalidas = {-1, 4};

        for (int voz : vozesInvalidas) {
            assertThrows(IllegalArgumentException.class, () -> configuracao.getInstrumento(voz));
            assertThrows(IllegalArgumentException.class, () -> configuracao.getOitava(voz));
            assertThrows(IllegalArgumentException.class, () -> configuracao.getVolume(voz));
        }
}
    private static Instrumento[] criarInstrumentos(int... valores) {
    Instrumento[] instrumentos = new Instrumento[valores.length];

    for (int i = 0; i < valores.length; i++) {
        instrumentos[i] = new Instrumento(valores[i]);
    }

    return instrumentos;
}
   
    private static Oitava[] criarOitavas(int... valores) {
    Oitava[] oitavas = new Oitava[valores.length];

    for (int i = 0; i < valores.length; i++) {
        oitavas[i] = new Oitava(valores[i]);
    }

    return oitavas;
}
    
    private static Volume[] criarVolumes(int... valores) {
    Volume[] volumes = new Volume[valores.length];

    for (int i = 0; i < valores.length; i++) {
        volumes[i] = new Volume(valores[i]);
    }

    return volumes;
}
}
