package Modelo;

public class Vinilo extends OrdenDecoracion implements Resumible{
    private String material;
    private String acabado;
    private static final double acabadoMate = 0;
    private static final double materialPvc = 3500;
    private static final double acabadoBrillante = 500;
    private static final double materialPapel = 2000;


    public Vinilo(String codigo, String descripcion, Integer cantidadDeSectores, String estado, String referenciaCliente, String material) {
        super(codigo, descripcion, cantidadDeSectores, estado, referenciaCliente);
        this.material = material;
    }

    public Vinilo(String codigo, String descripcion, int sectores, EstadoOrden estado, Cliente cliente, String material, String acabado) {
        super();
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    @Override
    public double calcularValor() {
        double costoMaterial = switch (material.toLowerCase()) {
            case "pvc" -> materialPvc;
            case "papel" -> materialPapel;
            default -> 0;
        };
        double costoAcabado = switch (acabado.toLowerCase()) {
            case "brillante" -> acabadoBrillante;
            case "mate" -> acabadoMate;
            default -> 0;
        };
        return costoMaterial + costoAcabado;
    }

    @Override
    public String getTipo() {
        return "";
    }

    @Override
    public double obtenerResumen() {
        return 0;
    }
}
