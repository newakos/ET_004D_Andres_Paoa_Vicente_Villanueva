package Modelo;

import exception.ValidacionException;
import exception.Validador;

public abstract class OrdenDecoracion implements Resumible {

    public static final int MIN_SECTORES = 1;
    public static final int MAX_SECTORES = 100;

    private int idOrden;
    private final String codigo;
    private String descripcion;
    private int cantidadSectores;
    private EstadoOrden estado;
    private Cliente cliente;

    protected OrdenDecoracion(String codigo, String descripcion, int cantidadSectores,
                              EstadoOrden estado, Cliente cliente) throws ValidacionException {
        this(0, codigo, descripcion, cantidadSectores, estado, cliente);
    }

    protected OrdenDecoracion(int idOrden, String codigo, String descripcion, int cantidadSectores,
                              EstadoOrden estado, Cliente cliente) throws ValidacionException {
        this.idOrden = idOrden;
        this.codigo = Validador.validarCodigoOrden(codigo);
        setDescripcion(descripcion);
        setCantidadSectores(cantidadSectores);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract double calcularValor();

    public abstract String getTipo();

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ValidacionException {
        this.descripcion = Validador.validarTexto(descripcion, "descripción");
    }

    public int getCantidadSectores() {
        return cantidadSectores;
    }

    public void setCantidadSectores(int cantidadSectores) throws ValidacionException {
        this.cantidadSectores = Validador.validarRango(
                cantidadSectores, MIN_SECTORES, MAX_SECTORES, "cantidad de sectores"
        );
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("El estado de la solicitud no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("La solicitud debe estar asociada a un cliente.");
        }
        this.cliente = cliente;
    }

    public String getReferenciaCliente() {
        return cliente != null ? cliente.getCodigo() + " - " + cliente.getNombre() : "";
    }
}
