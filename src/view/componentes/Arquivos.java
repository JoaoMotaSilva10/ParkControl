package view.componentes;

import java.awt.Component;
import java.io.File;
import java.nio.file.Path;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Escolha do local para salvar um arquivo. */
public final class Arquivos {

    private Arquivos() {
    }

    /** Retorna o caminho escolhido, ou null se o usuário cancelar. */
    public static Path escolherDestino(Component pai, String nomeSugerido, String extensao) {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Salvar arquivo");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivo " + extensao.toUpperCase(), extensao));
        seletor.setSelectedFile(new File(nomeSugerido));
        if (seletor.showSaveDialog(pai) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File arquivo = seletor.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith("." + extensao)) {
            arquivo = new File(arquivo.getParentFile(), arquivo.getName() + "." + extensao);
        }
        if (arquivo.exists() && !Mensagens.confirmar(pai,
                "O arquivo " + arquivo.getName() + " já existe. Deseja substituí-lo?")) {
            return null;
        }
        return arquivo.toPath();
    }
}
