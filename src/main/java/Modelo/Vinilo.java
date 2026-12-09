package Modelo;

import exception.ValidacionException;

import java.util.Locale;

public class Vinilo extends OrdenDecoracion {

    private static final double TARIFA_PAPEL = 2000.0;
    private static final double TARIFA_PVC = 3500.0;
    private static final double RECARGO_MATE = 0.0;
    private static final double RECARGO_BRILLANTE = 500.0;

    private String material;
    private String acabado;

    public Vinilo(String codigo, String descripcion, int cantidadSectores, EstadoOrden estado,
                  Cliente cliente, String material, String acabado) throws ValidacionException {
        this(0, codigo, descripcion, cantidadSectores, estado, cliente, material, acabado);
    }

    public Vinilo(int idOrden, String codigo, String descripcion, int cantidadSectores, EstadoOrden estado,
                  Cliente cliente, String material, String acabado) throws ValidacionException {
        super(idOrden, codigo, descripcion, cantidadSectores, estado, cliente);
        setMaterial(material);
        setAcabado(acabado);
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) throws ValidacionException {
        if (material == null) {
            throw new ValidacionException("Debe seleccionar el material del vinilo (Papel o PVC).");
        }
        String limpio = material.trim();
        if (limpio.equalsIgnoreCase("papel")) {
            this.material = "Papel";
        } else if (limpio.equalsIgnoreCase("pvc")) {
            this.material = "PVC";
        } else {
            throw new ValidacionException("Material inválido. Solo se permite 'Papel' o 'PVC'.");
        }
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) throws ValidacionException {
        if (acabado == null) {
            throw new ValidacionException("Debe seleccionar el acabado del vinilo (Mate o Brillante).");
        }
        String limpio = acabado.trim();
        if (limpio.equalsIgnoreCase("mate")) {
            this.acabado = "Mate";
        } else if (limpio.equalsIgnoreCase("brillante")) {
            this.acabado = "Brillante";
        } else {
            throw new ValidacionException("Acabado inválido. Solo se permite 'Mate' o 'Brillante'.");
        }
    }

    @Override
    public double calcularValor() {
        double tarifaMaterial = material.equalsIgnoreCase("pvc") ? TARIFA_PVC : TARIFA_PAPEL;
        double recargoAcabado = acabado.equalsIgnoreCase("brillante") ? RECARGO_BRILLANTE : RECARGO_MATE;
        return getCantidadSectores() * (tarifaMaterial + recargoAcabado);
    }

    @Override
    public String getTipo() {
        return "Vinilo";
    }

    @Override
    public String obtenerResumen() {
        String valorFmt = String.format(Locale.US, "$%,.0f", calcularValor()).replace(',', '.');
        return "Solicitud " + getCodigo() + " [Vinilo]"
                + "\nCliente: " + getReferenciaCliente()
                + "\nDescripción: " + getDescripcion()
                + "\nSectores: " + getCantidadSectores()
                + " | Material: " + material
                + " | Acabado: " + acabado
                + "\nEstado: " + getEstado().getEtiqueta()
                + " | Valor calculado: " + valorFmt;
    }
}
