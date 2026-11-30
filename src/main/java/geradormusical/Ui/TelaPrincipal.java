package geradormusical.Ui;

import geradormusical.audio.EstadoReproducao;
import geradormusical.controle.ControladorAplicacao;
import geradormusical.modelo.ConfiguracaoMusical;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.ParseException;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

public class TelaPrincipal {
    private static final int INTERVALO_ATUALIZACAO_REPRODUCAO_MS = 200;

    private final ControladorAplicacao controlador;
    private final JFrame janela;
    private final JTextArea areaTexto = new JTextArea();
    private final PainelConfiguracao painelConfiguracao = new PainelConfiguracao();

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

        janela = new JFrame("Gerador Musical");
        janela.setBounds(0, 0, 900, 600);
        janela.setLocationRelativeTo(null);
        janela.setMinimumSize(new Dimension(900, 600));
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setContentPane(criarPainelPrincipal());

        registrarEventos();
        iniciarAtualizacaoReproducao();
    }

    private JPanel criarPainelPrincipal() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(16, 16));
        painelPrincipal.setBackground(new Color(235, 238, 242));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("Gerador Musical");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        painelPrincipal.add(titulo, BorderLayout.NORTH);
        painelPrincipal.add(criarPainelEditor(), BorderLayout.CENTER);
        painelPrincipal.add(painelConfiguracao, BorderLayout.EAST);
        painelPrincipal.add(criarPainelBotoes(), BorderLayout.SOUTH);
        return painelPrincipal;
    }

    private JPanel criarPainelEditor() {
        areaTexto.setText("C:3 D:3 E:3 F:3 G:2");
        areaTexto.setCaretPosition(0);
        areaTexto.setBackground(Color.WHITE);
        areaTexto.setForeground(new Color(35, 40, 50));
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 16));
        areaTexto.setMargin(new Insets(12, 12, 12, 12));
        areaTexto.setLineWrap(false);

        JPanel painelTexto = new JPanel(new BorderLayout(0, 8));
        painelTexto.setOpaque(false);
        painelTexto.add(new JLabel("Digite seu texto"), BorderLayout.NORTH);
        painelTexto.add(new JScrollPane(areaTexto), BorderLayout.CENTER);
        painelTexto.add(criarPainelAjuda(), BorderLayout.SOUTH);
        return painelTexto;
    }

    private JPanel criarPainelBotoes() {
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
        return painelBotoes;
    }

    private void registrarEventos() {
        botaoAbrir.addActionListener(evento -> abrirTexto());
        botaoSalvar.addActionListener(evento -> salvarTexto());
        botaoExportar.addActionListener(evento -> exportarMidi());
        botaoGerar.addActionListener(evento -> gerarMusica());

        botaoReproduzir.addActionListener(evento -> executarAcao(controlador::reproduzir));
        botaoPausar.addActionListener(evento -> executarAcao(controlador::pausar));
        botaoRetomar.addActionListener(evento -> executarAcao(controlador::retomar));
        botaoParar.addActionListener(evento -> executarAcao(controlador::parar));
    }

    private void iniciarAtualizacaoReproducao() {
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

    private void abrirTexto() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Abrir Texto Musical");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos de texto (.txt)", "txt"));

        if (seletor.showOpenDialog(janela) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path caminho = seletor.getSelectedFile().toPath();
        definirOcupado(true);
        areaTexto.setEditable(false);

        SwingWorker<String, Void> leitura = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return controlador.abrirTexto(caminho);
            }

            @Override
            protected void done() {
                try {
                    String texto = get();
                    areaTexto.setText(texto);
                    areaTexto.setCaretPosition(0);
                } catch (InterruptedException erro) {
                    Thread.currentThread().interrupt();
                    mostrarErro("A leitura foi interrompida.");
                } catch (ExecutionException erro) {
                    mostrarErro(erro.getCause().getMessage());
                } finally {
                    areaTexto.setEditable(true);
                    definirOcupado(false);
                }
            }
        };

        leitura.execute();
    }

    private void salvarTexto() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Salvar texto musical");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos de texto (*.txt)", "txt"));

        if (seletor.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path destino = seletor.getSelectedFile().toPath();
        if (!destino.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt")) {
            destino = destino.resolveSibling(destino.getFileName() + ".txt");
        }

        if (Files.exists(destino)) {
            int resposta = JOptionPane.showConfirmDialog(janela, "Substituir o arquivo existente?",
                    "Salvar TXT", JOptionPane.YES_NO_OPTION);
            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Path caminhoSalvar = destino;
        String textoSalvar = areaTexto.getText();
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
                } catch (InterruptedException erro) {
                    Thread.currentThread().interrupt();
                    mostrarErro("O salvamento foi interrompido.");
                } catch (ExecutionException erro) {
                    mostrarErro(erro.getCause().getMessage());
                } finally {
                    definirOcupado(false);
                }
            }
        };

        gravacao.execute();
    }

    private void exportarMidi() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Exportar MIDI");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos MIDI (*.mid)", "mid"));

        if (seletor.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path destino = seletor.getSelectedFile().toPath();
        if (!destino.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".mid")) {
            destino = destino.resolveSibling(destino.getFileName() + ".mid");
        }

        if (Files.exists(destino)) {
            int resposta = JOptionPane.showConfirmDialog(janela, "Substituir o arquivo existente?",
                    "Exportar MIDI", JOptionPane.YES_NO_OPTION);
            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Path caminhoMidi = destino;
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
                } catch (InterruptedException erro) {
                    Thread.currentThread().interrupt();
                    mostrarErro("A exportação foi interrompida.");
                } catch (ExecutionException erro) {
                    mostrarErro(erro.getCause().getMessage());
                } finally {
                    definirOcupado(false);
                }
            }
        };

        exportacao.execute();
    }

    private void gerarMusica() {
        String texto = areaTexto.getText();
        ConfiguracaoMusical configuracao;
        try {
            configuracao = painelConfiguracao.obterConfiguracao();
        } catch (ParseException | IllegalArgumentException erro) {
            mostrarErro("Confira os valores dos parâmetros.");
            return;
        }

        definirOcupado(true);

        SwingWorker<Void, Void> tarefa = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                controlador.gerarMusica(texto, configuracao);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(janela, "Música gerada! Clique em Reproduzir.");
                } catch (InterruptedException erro) {
                    Thread.currentThread().interrupt();
                    mostrarErro("A geração foi interrompida.");
                } catch (ExecutionException erro) {
                    mostrarErro(erro.getCause().getMessage());
                } finally {
                    definirOcupado(false);
                }
            }
        };

        tarefa.execute();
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
