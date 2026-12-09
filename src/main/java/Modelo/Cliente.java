package Modelo;


import exception.ValidacionException;
import exception.Validador;
import sun.security.validator.ValidatorException;

public class Cliente {
    private int IdCliente;
    private String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) throws ValidacionException {
        this(0, codigo, nombre, correo);
    }

    public Cliente(int idCliente, String codigo, String nombre, String correo) throws ValidacionException {
        IdCliente = idCliente;
        this.codigo = Validador.validarCodigoCliente(codigo);
        this.nombre = nombre;
        this.correo = correo;
    }

    public int getIdCliente() {
        return IdCliente;
    }

    public void setIdCliente(int IdCliente) {
        this.IdCliente = IdCliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.validarCorreo(correo);
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidatorException {
        this.correo = Validador.validarCorreo(correo);
    }

}
