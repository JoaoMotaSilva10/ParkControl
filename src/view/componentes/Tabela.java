package view.componentes;

import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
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
        getTableHeader().setDefaultRenderer(new Cabecalho());
        setDefaultRenderer(Object.class, new Celula());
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

    private static class Celula extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionada, false, linha, coluna);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setToolTipText(valor == null ? null : valor.toString());
            return this;
        }
    }

    private static class Cabecalho extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, false, false, linha, coluna);
            setFont(Tema.negrito(12));
            setBackground(Tema.FUNDO);
            setForeground(Tema.TEXTO_SUAVE);
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            return this;
        }
    }
}
