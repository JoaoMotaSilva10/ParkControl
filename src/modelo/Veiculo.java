package modelo;

/** Veículo de um cliente. A placa é a identificação única (maiúscula e sem separadores). */
public class Veiculo {

    private final String placa;
    private final String modelo;
    private final String cor;
    private final String cpfCliente;

    public Veiculo(String placa, String modelo, String cor, String cpfCliente) {
        this.placa = placa;
        this.modelo = modelo;
        this.cor = cor;
        this.cpfCliente = cpfCliente;
    }

    public String getPlaca() {
        return placa;
    }

    public String getModelo() {
        return modelo;
    }

    public String getCor() {
        return cor;
    }

    public String getCpfCliente() {
        return cpfCliente;
    }
}
