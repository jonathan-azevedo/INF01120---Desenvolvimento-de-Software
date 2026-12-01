package geradormusical.Ui;
import javax.swing.JFrame;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.nio.file.Files;
import java.util.Locale;
import javax.swing.JOptionPane;

final class SeletorArquivoUi {
    private final JFrame janela;

    SeletorArquivoUi(JFrame janela) {
        this.janela = janela;
    }
    
    Path escolherTextoParaAbrir() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Abrir Texto Musical");
        seletor.setFileFilter(
                new FileNameExtensionFilter("Arquivos de texto (.txt)", "txt"));

        if (seletor.showOpenDialog(janela) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        return seletor.getSelectedFile().toPath();
    }

    Path escolherDestinoTexto() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Salvar texto musical");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos de texto (*.txt)", "txt"));

        if (seletor.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION){
            return null;
        }

        Path destino = adicionarExtensao(seletor.getSelectedFile().toPath(), ".txt");
        if (!confirmarSubstituicao(destino, "Salvar TXT")) {
            return null;
        }

        return destino;
    }

    Path escolherDestinoMidi() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Exportar MIDI");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos MIDI (*.mid)", "mid"));
        if (seletor.showSaveDialog(janela) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        Path destino = adicionarExtensao(
                seletor.getSelectedFile().toPath(), ".mid");

        if (!confirmarSubstituicao(destino, "Exportar MIDI")) {
            return null;
        }
        return destino;
    }

    private Path adicionarExtensao(Path caminho, String extensao) {
        String nome = caminho.getFileName().toString().toLowerCase(Locale.ROOT);
        if (nome.endsWith(extensao)) {
            return caminho;
        }
        return caminho.resolveSibling(caminho.getFileName() + extensao);
    }

    private boolean confirmarSubstituicao(Path destino, String titulo) {
        if (!Files.exists(destino)) {
            return true;
        }
        //Código da opcção no JOptionPane: YES_OPTION, NO_OPTION, CLOSED_OPTION
        int resposta = JOptionPane.showConfirmDialog(janela, "Substituir o arquivo existente?", titulo, JOptionPane.YES_NO_OPTION);
        return resposta == JOptionPane.YES_OPTION;
    }

}