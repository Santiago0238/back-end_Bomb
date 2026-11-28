package com.taller.proye01.DTO;

public class RestablecerPasswordDTO {

    private String mensaje;
    private String nombreUsuario;
    private String nuevaPassword;

    public RestablecerPasswordDTO(
            String mensaje,
            String nombreUsuario,
            String nuevaPassword) {

        this.mensaje = mensaje;
        this.nombreUsuario = nombreUsuario;
        this.nuevaPassword = nuevaPassword;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNuevaPassword() {
        return nuevaPassword;
    }
}