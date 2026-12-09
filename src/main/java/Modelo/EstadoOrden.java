package Modelo;

import exception.ValidacionException;

public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static EstadoOrden desdeEtiqueta(String texto) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El estado de la solicitud es obligatorio.");
        }
        String limpio = texto.trim();
        for (EstadoOrden estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(limpio) || estado.name().equalsIgnoreCase(limpio)) {
                return estado;
            }
        }
        throw new ValidacionException(
                "Estado inválido: '" + texto + "'. Valores permitidos: Pendiente, En proceso, Finalizada."
        );
    }
}
