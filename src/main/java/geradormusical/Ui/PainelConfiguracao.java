package geradormusical.Ui;


import geradormusical.modelo.CatalogoInstrumentos;
import geradormusical.modelo.ConfiguracaoMusical;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.ParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import geradormusical.modelo.Bpm;
import geradormusical.modelo.Instrumento;
import geradormusical.modelo.Oitava;
import geradormusical.modelo.Volume;

final class PainelConfiguracao extends JPanel {
    private final CatalogoInstrumentos catalogo = new CatalogoInstrumentos();
    private final JComboBox<String> seletorVozes;
    private final JComboBox<CatalogoInstrumentos.Instrumento> seletorInstrumento;
    private final JSpinner spinnerBpm;
    private final JSpinner spinnerVolume;
    private final JSpinner spinnerOitava;
    private final int[] volumes = new int[ConfiguracaoMusical.QUANTIDADE_VOZES];
    private final int[] oitavas = new int[ConfiguracaoMusical.QUANTIDADE_VOZES];
    private final int[] instrumentos = new int[ConfiguracaoMusical.QUANTIDADE_VOZES];

    PainelConfiguracao() {
        super(new BorderLayout(0, 10));
        ConfiguracaoMusical padrao = ConfiguracaoMusical.configuracaoPadrao();
        copiarValoresPorVoz(padrao);

        seletorVozes = criarSeletorVozes();
        seletorInstrumento = new JComboBox<>(
                catalogo.obterInstrumentos().toArray(new CatalogoInstrumentos.Instrumento[0]));
        seletorInstrumento.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        seletorInstrumento.setBackground(Color.WHITE);
        seletorInstrumento.setSelectedItem(catalogo.obterPorNumeroPrograma(instrumentos[0]));

        spinnerBpm = criarSpinner(padrao.getBpm(),
                ConfiguracaoMusical.BPM_MINIMO, ConfiguracaoMusical.BPM_MAXIMO, 10);
        spinnerVolume = criarSpinner(volumes[0],
                ConfiguracaoMusical.VOLUME_MINIMO, ConfiguracaoMusical.VOLUME_MAXIMO, 1);
        spinnerOitava = criarSpinner(oitavas[0],
                ConfiguracaoMusical.OITAVA_MINIMA, ConfiguracaoMusical.OITAVA_MAXIMA, 1);

        setPreferredSize(new Dimension(220, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(new JLabel("Parâmetros iniciais", JLabel.CENTER), BorderLayout.NORTH);
        add(criarAreaCampos(), BorderLayout.CENTER);

        JButton botaoRestaurar = new JButton("Restaurar Padrões");
        botaoRestaurar.addActionListener(evento -> restaurarPadroes());
        add(botaoRestaurar, BorderLayout.SOUTH);
        registrarEventos();
    }

    private JComboBox<String> criarSeletorVozes() {
        String[] nomes = new String[ConfiguracaoMusical.QUANTIDADE_VOZES];
        for (int voz = 0; voz < nomes.length; voz++) {
            nomes[voz] = "Voz " + voz;
        }

        JComboBox<String> seletor = new JComboBox<>(nomes);
        seletor.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        seletor.setBackground(Color.WHITE);
        return seletor;
    }

    private JSpinner criarSpinner(int valor, int minimo, int maximo, int passo) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(valor, minimo, maximo, passo));
        spinner.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.getTextField().setHorizontalAlignment(JTextField.LEFT);
        spinner.setPreferredSize(new Dimension(180, 26));
        return spinner;
    }

    private JPanel criarAreaCampos() {
        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 4));
        campos.setBackground(Color.WHITE);
        campos.add(criarCampo("VOZ", seletorVozes));
        campos.add(criarCampo("BPM", spinnerBpm));
        campos.add(criarCampo("VOLUME", spinnerVolume));
        campos.add(criarCampo("OITAVA", spinnerOitava));
        campos.add(criarCampo("INSTRUMENTO", seletorInstrumento));

        JPanel areaCampos = new JPanel(new BorderLayout());
        areaCampos.setBackground(Color.WHITE);
        areaCampos.add(campos, BorderLayout.NORTH);
        return areaCampos;
    }

    private JPanel criarCampo(String rotulo, JComponent componente) {
        JPanel campo = new JPanel(new GridLayout(2, 1, 0, 3));
        campo.setBackground(Color.WHITE);
        campo.setBorder(BorderFactory.createEmptyBorder(2, 20, 0, 20));
        campo.add(new JLabel(rotulo, JLabel.CENTER));
        campo.add(componente);
        return campo;
    }

    private void registrarEventos() {
        seletorVozes.addActionListener(evento -> mostrarVozSelecionada());
        spinnerVolume.addChangeListener(evento -> {
            int voz = seletorVozes.getSelectedIndex();
            volumes[voz] = ((Number) spinnerVolume.getValue()).intValue();
        });
        spinnerOitava.addChangeListener(evento -> {
            int voz = seletorVozes.getSelectedIndex();
            oitavas[voz] = ((Number) spinnerOitava.getValue()).intValue();
        });
        seletorInstrumento.addActionListener(evento -> {
            int voz = seletorVozes.getSelectedIndex();
            CatalogoInstrumentos.Instrumento instrumento =
                    (CatalogoInstrumentos.Instrumento) seletorInstrumento.getSelectedItem();
            if (instrumento != null) {
                instrumentos[voz] = instrumento.numeroPrograma();
            }
        });
    }

    private void copiarValoresPorVoz(ConfiguracaoMusical configuracao) {
        for (int voz = 0; voz < ConfiguracaoMusical.QUANTIDADE_VOZES; voz++) {
            volumes[voz] = configuracao.getVolume(voz);
            oitavas[voz] = configuracao.getOitava(voz);
            instrumentos[voz] = configuracao.getInstrumento(voz);
        }
    }

    private void restaurarPadroes() {
        ConfiguracaoMusical padrao = ConfiguracaoMusical.configuracaoPadrao();
        copiarValoresPorVoz(padrao);
        spinnerBpm.setValue(padrao.getBpm());
        mostrarVozSelecionada();
    }

    private void mostrarVozSelecionada() {
        int voz = seletorVozes.getSelectedIndex();
        spinnerVolume.setValue(volumes[voz]);
        spinnerOitava.setValue(oitavas[voz]);
        seletorInstrumento.setSelectedItem(catalogo.obterPorNumeroPrograma(instrumentos[voz]));
    }

    ConfiguracaoMusical obterConfiguracao() throws ParseException {
        spinnerBpm.commitEdit();
        spinnerVolume.commitEdit();
        spinnerOitava.commitEdit();

        Instrumento[] instrumentosConfigurados = new Instrumento[instrumentos.length];
        Oitava[] oitavasConfiguradas = new Oitava[oitavas.length];
        Volume[] volumesConfigurados = new Volume[volumes.length];

        for (int i = 0; i < instrumentos.length; i++) {
         instrumentosConfigurados[i] = new Instrumento(instrumentos[i]);
         oitavasConfiguradas[i] = new Oitava(oitavas[i]);
         volumesConfigurados[i] = new Volume(volumes[i]);
        }

        Bpm bpm = new Bpm(((Number) spinnerBpm.getValue()).intValue());

        return new ConfiguracaoMusical(bpm, instrumentosConfigurados, oitavasConfiguradas, volumesConfigurados);
    }
}
