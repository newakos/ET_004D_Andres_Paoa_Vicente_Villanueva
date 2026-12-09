package Modelo;


import exception.ValidacionException;

public class Pintura extends OrdenDecoracion implements Resumible {
    public static final int MIN_METROS = 1;
    public static final int MAX_METROS = 500;
    private double metrosCuadrados;
    private String superficie;
    private static final double tarifaSuperficieLisa = 50;
    private static final double tarifaSuperficieRugosa = 150;

    public Pintura(String codigo, String descripcion, int cantidadSectores, EstadoOrden estado, Object o, double metrosCuadrados, String superficie) throws ValidacionException {
        super(codigo, descripcion, cantidadSectores, estado, o);
        this.metrosCuadrados = metrosCuadrados;
        this.superficie = superficie;
    }

    public double getMetrosCuadrados() {
        return metrosCuadrados;
    }
    public void setMetrosCuadrados(double metrosCuadrados) throws ValidacionException {
        if(metrosCuadrados < MIN_METROS || metrosCuadrados > MAX_METROS) {
            throw new ValidacionException("MetrosCuadrados invalido");
        }
        this.metrosCuadrados = metrosCuadrados;
    }


    public String getSuperficie() {
        return superficie;
    }
    public void setSuperficie(String superficie) throws ValidacionException {
        if (superficie == null || (!superficie.equalsIgnoreCase("lisa") && !superficie.equalsIgnoreCase("rugosa")))
        throw new ValidacionException("Superficie invalido");
        }

    @Override
    public double calcularValor() {
        double tarifa;
        if (superficie.equalsIgnoreCase("lisa")) {
            tarifa = tarifaSuperficieLisa;
        } else {
            tarifa = tarifaSuperficieRugosa;
        }
        return getCantidadSectores() * metrosCuadrados * tarifa;

    }

    @Override
    public String getTipo() {
        return "Pintura";
    }

    @Override
    public String obtenerResumen() {
        return "Orden " + getCodigo() + " [Pintura] - " + getDescripcion()
                + " | Sectores: " + getCantidadSectores()
                + " | Metros cuadrados: " + metrosCuadrados
                + " | Superficie: " + superficie
                + " | Valor: $" + calcularValor();
    }

}










