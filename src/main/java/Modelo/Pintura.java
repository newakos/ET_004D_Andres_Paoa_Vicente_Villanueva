package Modelo;

import exception.ValidacionException;
import exception.Validador;

import java.util.Locale;

public class Pintura extends OrdenDecoracion {

    public static final double MIN_METROS = 1.0;
    public static final double MAX_METROS = 500.0;
    private static final double TARIFA_SUPERFICIE_LISA = 50.0;
    private static final double TARIFA_SUPERFICIE_RUGOSA = 150.0;

    private double metrosCuadrados;
    private String superficie;

    public Pintura(String codigo, String descripcion, int cantidadSectores, EstadoOrden estado,
                   Cliente cliente, double metrosCuadrados, String superficie) throws ValidacionException {
        this(0, codigo, descripcion, cantidadSectores, estado, cliente, metrosCuadrados, superficie);
    }

    public Pintura(int idOrden, String codigo, String descripcion, int cantidadSectores, EstadoOrden estado,
                   Cliente cliente, double metrosCuadrados, String superficie) throws ValidacionException {
        super(idOrden, codigo, descripcion, cantidadSectores, estado, cliente);
        setMetrosCuadrados(metrosCuadrados);
        setSuperficie(superficie);
    }

    public double getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(double metrosCuadrados) throws ValidacionException {
        this.metrosCuadrados = Validador.validarRango(
                metrosCuadrados, MIN_METROS, MAX_METROS, "metros cuadrados"
        );
    }

    public String getSuperficie() {
        return superficie;
    }

    public void setSuperficie(String superficie) throws ValidacionException {
        if (superficie == null) {
            throw new ValidacionException("Debe seleccionar el tipo de superficie (Lisa o Rugosa).");
        }
        String limpio = superficie.trim();
        if (limpio.equalsIgnoreCase("lisa")) {
            this.superficie = "Lisa";
        } else if (limpio.equalsIgnoreCase("rugosa")) {
            this.superficie = "Rugosa";
        } else {
            throw new ValidacionException("Superficie inválida. Solo se permite 'Lisa' o 'Rugosa'.");
        }
    }

    @Override
    public double calcularValor() {
        double tarifa = superficie.equalsIgnoreCase("lisa")
                ? TARIFA_SUPERFICIE_LISA
                : TARIFA_SUPERFICIE_RUGOSA;
        return getCantidadSectores() * metrosCuadrados * tarifa;
    }

    @Override
    public String getTipo() {
        return "Pintura";
    }

    @Override
    public String obtenerResumen() {
        String valorFmt = String.format(Locale.US, "$%,.0f", calcularValor()).replace(',', '.');
        return "Solicitud " + getCodigo() + " [Pintura]"
                + "\nCliente: " + getReferenciaCliente()
                + "\nDescripción: " + getDescripcion()
                + "\nSectores: " + getCantidadSectores()
                + " | Metros cuadrados: " + metrosCuadrados + " m²"
                + " | Superficie: " + superficie
                + "\nEstado: " + getEstado().getEtiqueta()
                + " | Valor calculado: " + valorFmt;
    }
}
