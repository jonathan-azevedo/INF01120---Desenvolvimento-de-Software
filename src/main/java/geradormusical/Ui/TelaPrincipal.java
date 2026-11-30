package geradormusical.Ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.JFrame;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import geradormusical.audio.EstadoReproducao;
import geradormusical.controle.ControladorAplicacao;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;
import java.util.concurrent.ExecutionException;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.nio.file.Path;
import geradormusical.modelo.ConfiguracaoMusical;
import geradormusical.modelo.CatalogoInstrumentos;
import java.nio.file.Files;

public class TelaPrincipal {
    private static final int INTERVALO_ATUALIZACAO_REPRODUCAO_MS = 200;

    private JFrame janela;
    private JTextArea AreaTexto;
    private SpinnerNumberModel modeloBpm;
    private SpinnerNumberModel modeloSom;
    private SpinnerNumberModel modeloOitava;
    private JComboBox<CatalogoInstrumentos.Instrumento> seletorInstrumento;
    private CatalogoInstrumentos catalogo = new CatalogoInstrumentos();
    private JButton BotaoRestaurar;
    private JComboBox<String> seletorVozes;
    private int[] VolumeporVoz = new int[4];
    private int[] OitavaporVoz = new int[4];
    private int[] InstrumentoVoz = new int[4];
    private final ControladorAplicacao controlador;
    private JSpinner spinnerBpm;
    private JSpinner spinnerVolume;
    private JSpinner spinnerOitava;

    private final JButton botaoExportar = new JButton("Exportar MIDI");
    private final JButton botaoSalvar = new JButton("Salvar TXT");
    private final JButton botaoAbrir = new JButton("Abrir TXT");
    private final JButton botaoGerar = new JButton("Gerar música");
    private final JButton botaoReproduzir = new JButton("Reproduzir");
    private final JButton botaoPausar = new JButton("Pausar");
    private final JButton botaoRetomar = new JButton("Retomar");
    private final JButton botaoParar = new JButton("Parar");
    private boolean ocupado;

    public TelaPrincipal(ControladorAplicacao controlador) {
        this.controlador = controlador;

        ConfiguracaoMusical config = ConfiguracaoMusical.configuracaoPadrao();
        for (int i = 0; i < ConfiguracaoMusical.QUANTIDADE_VOZES; i++) {
            VolumeporVoz[i] = config.getVolume(i);
            OitavaporVoz[i] = config.getOitava(i);
            InstrumentoVoz[i] = config.getInstrumento(i);
        }

        janela = new JFrame("Gerador Musical");
        janela.setBounds(0, 0, 900, 600);
        janela.setLocationRelativeTo(null);
        janela.setMinimumSize(new Dimension(900, 600));
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel painelPrincipal = new JPanel(new BorderLayout(16, 16));
        painelPrincipal.setBackground(new Color(235, 238, 242));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        janela.setContentPane(painelPrincipal);
        JLabel titulo = new JLabel("Gerador Musical");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        painelPrincipal.add(titulo, BorderLayout.NORTH);

        AreaTexto = new JTextArea();
        AreaTexto.setText("C:3 D:3 E:3 F:3 G:2");
        AreaTexto.setCaretPosition(0);
        AreaTexto.setBackground(Color.WHITE);
        AreaTexto.setForeground(new Color(35, 40, 50));
        AreaTexto.setFont(new Font("Monospaced", Font.PLAIN, 16));
        AreaTexto.setMargin(new Insets(12, 12, 12, 12));
        AreaTexto.setLineWrap(false);
        JScrollPane rolagemTexto = new JScrollPane(AreaTexto);

        JPanel painelTexto = new JPanel(new BorderLayout(0, 8));
        painelTexto.setOpaque(false);
        painelTexto.add(new JLabel("Digite seu texto"), BorderLayout.NORTH);
        painelTexto.add(rolagemTexto, BorderLayout.CENTER);
        painelTexto.add(new JLabel("Digite seu texto"), BorderLayout.NORTH);
        painelTexto.add(rolagemTexto, BorderLayout.CENTER);
        painelTexto.add(criarPainelAjuda(), BorderLayout.SOUTH);
        painelPrincipal.add(painelTexto, BorderLayout.CENTER);
        painelPrincipal.add(painelTexto, BorderLayout.CENTER);

        String[] Vozes = {"Voz 0", "Voz 1", "Voz 2", "Voz 3"};
        seletorVozes = new JComboBox<>(Vozes);
        seletorVozes.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        seletorVozes.setBackground(Color.WHITE);
        JPanel painelVoz = new JPanel(new java.awt.GridLayout(2, 1, 0, 3));
        painelVoz.setBackground(Color.WHITE);
        painelVoz.setBorder(BorderFactory.createEmptyBorder(2, 20, 0, 20));
        painelVoz.add(new JLabel("VOZ", JLabel.CENTER));
        painelVoz.add(seletorVozes);

        modeloBpm = new SpinnerNumberModel(config.getBpm(), ConfiguracaoMusical.BPM_MINIMO, ConfiguracaoMusical.BPM_MAXIMO, 10);
        spinnerBpm = new JSpinner(modeloBpm);
        spinnerBpm.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        ((JSpinner.DefaultEditor) spinnerBpm.getEditor()).getTextField().setHorizontalAlignment(JTextField.LEFT);
        spinnerBpm.setPreferredSize(new Dimension(180, 26));
        JPanel painelbpm = new JPanel(new java.awt.GridLayout(2, 1, 0, 3));
        painelbpm.setBackground(Color.WHITE);
        painelbpm.setBorder(BorderFactory.createEmptyBorder(2, 20, 0, 20));
        painelbpm.add(new JLabel("BPM", JLabel.CENTER));
        painelbpm.add(spinnerBpm);

        modeloSom = new SpinnerNumberModel(100, ConfiguracaoMusical.VOLUME_MINIMO, ConfiguracaoMusical.VOLUME_MAXIMO, 1);
        spinnerVolume = new JSpinner(modeloSom);
        spinnerVolume.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        ((JSpinner.DefaultEditor) spinnerVolume.getEditor()).getTextField().setHorizontalAlignment(JTextField.LEFT);
        spinnerVolume.setPreferredSize(new Dimension(180, 26));
        JPanel painelsom = new JPanel(new java.awt.GridLayout(2, 1, 0, 3));
        painelsom.setBorder(BorderFactory.createEmptyBorder(2, 20, 0, 20));
        painelsom.add(new JLabel("VOLUME", JLabel.CENTER));
        painelsom.add(spinnerVolume);
        painelsom.setBackground(Color.WHITE);

        modeloOitava = new SpinnerNumberModel(6, ConfiguracaoMusical.OITAVA_MINIMA, ConfiguracaoMusical.OITAVA_MAXIMA, 1);
        spinnerOitava = new JSpinner(modeloOitava);
        spinnerOitava.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        ((JSpinner.DefaultEditor) spinnerOitava.getEditor()).getTextField().setHorizontalAlignment(JTextField.LEFT);
        spinnerOitava.setPreferredSize(new Dimension(180, 26));
        JPanel painelOitava = new JPanel(new java.awt.GridLayout(2, 1, 0, 3));
        painelOitava.setBorder(BorderFactory.createEmptyBorder(2, 20, 0, 20));
        painelOitava.add(new JLabel("OITAVA", JLabel.CENTER));
        painelOitava.add(spinnerOitava);
        painelOitava.setBackground(Color.WHITE);

        seletorInstrumento = new JComboBox<>(
            catalogo.obterInstrumentos().toArray(new CatalogoInstrumentos.Instrumento[0])
        );
        seletorInstrumento.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        seletorInstrumento.setBackground(Color.WHITE);
        seletorInstrumento.setSelectedItem(catalogo.obterPorNumeroPrograma(InstrumentoVoz[0]));
        JPanel painelInstrumento = new JPanel(new java.awt.GridLayout(2, 1, 0, 3));
        painelInstrumento.setBorder(BorderFactory.createEmptyBorder(2, 20, 0, 20));
        painelInstrumento.add(new JLabel("INSTRUMENTO", JLabel.CENTER));
        painelInstrumento.add(seletorInstrumento);
        painelInstrumento.setBackground(Color.WHITE);
        JPanel painelConfiguracoes = new JPanel(new BorderLayout(0, 10));
        painelConfiguracoes.setPreferredSize(new Dimension(220, 0));
        painelConfiguracoes.setBackground(Color.WHITE);
        painelConfiguracoes.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        painelConfiguracoes.add(new JLabel("Parâmetros iniciais", JLabel.CENTER), BorderLayout.NORTH);
        painelPrincipal.add(painelConfiguracoes, BorderLayout.EAST);

        JPanel camposConfiguracao = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        camposConfiguracao.setBackground(Color.WHITE);
        camposConfiguracao.add(painelVoz);
        camposConfiguracao.add(painelbpm);
        camposConfiguracao.add(painelsom);
        camposConfiguracao.add(painelOitava);
        camposConfiguracao.add(painelInstrumento);

        JPanel areaCampos = new JPanel(new BorderLayout());
        areaCampos.setBackground(Color.WHITE);
        areaCampos.add(camposConfiguracao, BorderLayout.NORTH);
        painelConfiguracoes.add(areaCampos, BorderLayout.CENTER);

        BotaoRestaurar = new JButton("Restaurar Padrões");
        painelConfiguracoes.add(BotaoRestaurar, BorderLayout.SOUTH);
        BotaoRestaurar.addActionListener(evento -> restaurarPadroes());

        seletorVozes.addActionListener(evento -> mostrarVozSelecionada());

        modeloSom.addChangeListener(evento -> {
            int VozSelecionada = seletorVozes.getSelectedIndex();
            VolumeporVoz[VozSelecionada] = modeloSom.getNumber().intValue();
        });

        modeloOitava.addChangeListener(evento -> {
            int VozSelecionada = seletorVozes.getSelectedIndex();
            OitavaporVoz[VozSelecionada] = modeloOitava.getNumber().intValue();
        });

        seletorInstrumento.addActionListener(evento -> {
            int VozSelecionada = seletorVozes.getSelectedIndex();
            CatalogoInstrumentos.Instrumento instrumentoSelecionado =
                (CatalogoInstrumentos.Instrumento) seletorInstrumento.getSelectedItem();
            if (instrumentoSelecionado != null) {
                InstrumentoVoz[VozSelecionada] = instrumentoSelecionado.numeroPrograma();
            }
        });

        JPanel painelBotoes = new JPanel();
        painelBotoes.setOpaque(false);

        painelBotoes.add(botaoSalvar);
        painelBotoes.add(botaoAbrir);
        painelBotoes.add(botaoGerar);
        painelBotoes.add(botaoReproduzir);
        painelBotoes.add(botaoPausar);
        painelBotoes.add(botaoRetomar);
        painelBotoes.add(botaoParar);
        painelBotoes.add(botaoExportar);

        painelPrincipal.add(painelBotoes, BorderLayout.SOUTH);

        botaoAbrir.addActionListener(evento -> {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Abrir Texto Musical");
        seletor.setFileFilter( new FileNameExtensionFilter("Arquivos de texto (.txt)", "txt"));

        if(seletor.showOpenDialog(janela) != JFileChooser.APPROVE_OPTION){
            return;
        }
        
        Path caminho = seletor.getSelectedFile().toPath();

        definirOcupado(true);
        AreaTexto.setEditable(false);
        


        SwingWorker<String, Void> leitura = new SwingWorker<>() {
        @Override
        protected String doInBackground() throws Exception {
        return controlador.abrirTexto(caminho);
        }

        @Override
        protected void done() {
            try {
                String texto = get();
                AreaTexto.setText(texto);
                AreaTexto.setCaretPosition(0);
            } 
            catch (InterruptedException erro) {
                Thread.currentThread().interrupt();
                mostrarErro("A leitura foi interrompida.");
            } 
            catch (ExecutionException erro) {
                mostrarErro(erro.getCause().getMessage());
            } 
            finally {
                AreaTexto.setEditable(true);
                definirOcupado(false);
            
            }
        }
        };

        leitura.execute();

        });

    botaoSalvar.addActionListener(evento -> {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Salvar texto musical");
        seletor.setFileFilter(
                new FileNameExtensionFilter("Arquivos de texto (*.txt)", "txt")
        );

        if (seletor.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path destino = seletor.getSelectedFile().toPath();

        if (!destino.getFileName().toString()
                .toLowerCase(java.util.Locale.ROOT).endsWith(".txt")) {
            destino = destino.resolveSibling(destino.getFileName() + ".txt");
        }

        if (Files.exists(destino)) {
            int resposta = JOptionPane.showConfirmDialog(
                    janela,
                    "Substituir o arquivo existente?",
                    "Salvar TXT",
                    JOptionPane.YES_NO_OPTION
            );

            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        final Path caminhoSalvar = destino;
        final String textoSalvar = AreaTexto.getText();

        definirOcupado(true);


        SwingWorker<Void, Void> gravacao = new SwingWorker<>() {
        @Override
        protected Void doInBackground() throws Exception {
            controlador.salvarTexto(textoSalvar, caminhoSalvar);
            return null;
        }

        @Override
        protected void done() {
            try {
                get();
                JOptionPane.showMessageDialog(janela, "Texto salvo.");
            }
            catch (InterruptedException erro) {
                Thread.currentThread().interrupt();
                mostrarErro("O salvamento foi interrompido.");
            }
            catch (ExecutionException erro) {
                mostrarErro(erro.getCause().getMessage());
            }
            finally {
                definirOcupado(false);
            }
        }
        };

        gravacao.execute();
    });

   botaoExportar.addActionListener(evento -> {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Exportar MIDI");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos MIDI (*.mid)", "mid"));

        if(seletor.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION){
            return;
        }

        Path destino = seletor.getSelectedFile().toPath();

        if(!destino.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".mid")){
            destino = destino.resolveSibling(destino.getFileName() + ".mid");
        }

        if(Files.exists(destino)){
            int resposta = JOptionPane.showConfirmDialog(janela, "Substituir o arquivo existente?", "Exportar MIDI", JOptionPane.YES_NO_OPTION);

        if(resposta != JOptionPane.YES_OPTION){
            return;
        }

        }

        final Path caminhoMidi = destino;
        definirOcupado(true);

        SwingWorker<Void, Void> exportacao = new SwingWorker<>() {
         @Override
         protected Void doInBackground() throws Exception {
            controlador.exportarMidi(caminhoMidi);
            return null;
         }

         @Override
         protected void done() {
            try {
                get();
                JOptionPane.showMessageDialog(janela, "MIDI exportado.");
            }
            catch(InterruptedException erro){
                Thread.currentThread().interrupt();
                mostrarErro("A exportação foi interrompida.");
            }
            catch(ExecutionException erro){
                mostrarErro(erro.getCause().getMessage());
            }
            finally {
                definirOcupado(false);
            }
        }
    };

    exportacao.execute();
});


    botaoGerar.addActionListener(evento -> {
            final String texto = AreaTexto.getText();
            final ConfiguracaoMusical configuracao;

            try {configuracao = obterConfiguracaoDaTela();} 
            catch (ParseException | IllegalArgumentException erro) {
                mostrarErro("Confira os valores dos parâmetros.");
                return;
            }

            definirOcupado(true);

            SwingWorker<Void, Void> tarefa = new SwingWorker<>(){
                @Override
                protected Void doInBackground(){
                    TelaPrincipal.this.controlador.gerarMusica(texto, configuracao);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(janela, "Música gerada! Clique em Reproduzir.");
                    } 
                    catch (InterruptedException erro) {
                        Thread.currentThread().interrupt();
                        mostrarErro("A geração foi interrompida.");
                    } 
                    catch (ExecutionException erro) {
                        Throwable causa = erro.getCause();
                        mostrarErro(causa.getMessage());
                    } 
                    finally {
                        definirOcupado(false);
                    }
                }
            };

            tarefa.execute();
        });

    botaoReproduzir.addActionListener(evento -> executarAcao(controlador::reproduzir));
    botaoPausar.addActionListener(evento -> executarAcao(controlador::pausar));
    botaoRetomar.addActionListener(evento -> executarAcao(controlador::retomar));
    botaoParar.addActionListener(evento -> executarAcao(controlador::parar));

        Timer timerReproducao = new Timer(INTERVALO_ATUALIZACAO_REPRODUCAO_MS,
                evento -> atualizarBotoes());

        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                timerReproducao.stop();
                controlador.encerrar();
            }
        });

        atualizarBotoes();
        timerReproducao.start();
    }

    private JPanel criarPainelAjuda() {
        JPanel painelAjuda = new JPanel(new BorderLayout());

        painelAjuda.setBackground(new Color(245, 248, 255));
        painelAjuda.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Como escrever sua música"),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)
            )
        );

        JLabel explicacao = new JLabel(
            "<html>"
            + "Use <b>NOTA:DURAÇÃO</b>, separando as notas por espaços.<br>"
            + "<b>Notas:</b> C=Dó, D=Ré, E=Mi, F=Fá, G=Sol, A=Lá, B=Si.<br>"
            + "<b>Duração:</b> 1 a 7, da mais longa à mais curta; "
            + "3 = uma batida.<br>"
            + "<b>Exemplo:</b> C:3 D:3 E:3 C:2. "
            + "Use # ou b para acidentes: C#:3 ou Db:3.<br>"
            + "Cada linha preenchida é uma voz (até 4). "
            + "Clique em <b>Gerar música</b> e depois em <b>Reproduzir</b>."
            + "</html>"
        );

        explicacao.setFont(new Font("Arial", Font.PLAIN, 12));
        explicacao.setForeground(new Color(35, 40, 50));

        painelAjuda.add(explicacao, BorderLayout.CENTER);

        return painelAjuda;
    }

    private void restaurarPadroes() {
        ConfiguracaoMusical config = ConfiguracaoMusical.configuracaoPadrao();

        for (int i = 0; i < ConfiguracaoMusical.QUANTIDADE_VOZES; i++) {
            VolumeporVoz[i] = config.getVolume(i);
            OitavaporVoz[i] = config.getOitava(i);
            InstrumentoVoz[i] = config.getInstrumento(i);
        }

        modeloBpm.setValue(config.getBpm());
        mostrarVozSelecionada();
    }

    private void mostrarVozSelecionada() {
        int voz = seletorVozes.getSelectedIndex();

        modeloSom.setValue(VolumeporVoz[voz]);
        modeloOitava.setValue(OitavaporVoz[voz]);
        seletorInstrumento.setSelectedItem(catalogo.obterPorNumeroPrograma(InstrumentoVoz[voz]));
    }

    private ConfiguracaoMusical obterConfiguracaoDaTela() throws ParseException{

        spinnerBpm.commitEdit();
        spinnerVolume.commitEdit();
        spinnerOitava.commitEdit();

        return new ConfiguracaoMusical(
            modeloBpm.getNumber().intValue(),
            InstrumentoVoz,
            OitavaporVoz,
            VolumeporVoz
        );
    }

    public void MostrarTela() {
        janela.setVisible(true);
    }

    private void definirOcupado(boolean ocupado) {
        this.ocupado = ocupado;
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        boolean livre = !ocupado;
        boolean temGeracao = livre && controlador.temGeracao();

        botaoAbrir.setEnabled(livre);
        botaoSalvar.setEnabled(livre);
        botaoGerar.setEnabled(livre);
        botaoExportar.setEnabled(temGeracao);

        EstadoReproducao estado = EstadoReproducao.VAZIO;
        if (temGeracao) {
            estado = controlador.obterEstadoReproducao();
        }

        botaoReproduzir.setEnabled(estado == EstadoReproducao.PRONTO
                || estado == EstadoReproducao.FINALIZADO);
        botaoPausar.setEnabled(estado == EstadoReproducao.REPRODUZINDO);
        botaoRetomar.setEnabled(estado == EstadoReproducao.PAUSADO);
        botaoParar.setEnabled(estado == EstadoReproducao.REPRODUZINDO
                || estado == EstadoReproducao.PAUSADO);
    }

    private void executarAcao(Runnable acao) {
        try {
            acao.run();
        } 
        catch (RuntimeException erro) {
            mostrarErro(erro.getMessage());
        } finally {
            atualizarBotoes();
        }
    }

    private void mostrarErro(String mensagem){
        if(mensagem == null){
             mensagem = "Não foi possível concluir a operação.";
         }

        JOptionPane.showMessageDialog(janela, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
    
}
