package view.componentes;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** JTable somente para consulta, com o estilo do sistema. */
public class Tabela extends JTable {

    private static final long serialVersionUID = 1L;

    public Tabela(String... colunas) {
        super(new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        });
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(28);
        setFont(Tema.fonte(13));
        setForeground(Tema.TEXTO);
        setShowVerticalLines(false);
        setGridColor(Tema.CINZA);
        setSelectionBackground(Tema.AZUL);
        setSelectionForeground(Tema.AZUL_TEXTO);
        setFillsViewportHeight(true);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setFont(Tema.negrito(12));
        getTableHeader().setForeground(Tema.TEXTO_SUAVE);
    }

    public void limpar() {
        ((DefaultTableModel) getModel()).setRowCount(0);
    }

    public void adicionar(Object... valores) {
        ((DefaultTableModel) getModel()).addRow(valores);
    }

    /** Define a largura preferida de cada coluna. */
    public void larguras(int... larguras) {
        for (int i = 0; i < larguras.length; i++) {
            getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
    }
}
