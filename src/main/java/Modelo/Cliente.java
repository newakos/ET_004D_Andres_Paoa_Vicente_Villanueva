package Modelo;

import exception.ValidacionException;
import exception.Validador;

import java.util.Objects;

public class Cliente {
    private int idCliente;
    private String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) throws ValidacionException {
        this(0, codigo, nombre, correo);
    }

    public Cliente(int idCliente, String codigo, String nombre, String correo) throws ValidacionException {
        this.idCliente = idCliente;
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionException {
        this.codigo = Validador.validarCodigoCliente(codigo);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validador.validarTexto(nombre, "nombre del cliente");
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        this.correo = Validador.validarCorreo(correo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente other)) return false;
        if (this.idCliente > 0 && other.idCliente > 0) {
            return this.idCliente == other.idCliente;
        }
        return Objects.equals(this.codigo, other.codigo);
    }

    @Override
    public int hashCode() {
        return idCliente > 0 ? Objects.hash(idCliente) : Objects.hash(codigo);
    }
}
