package com.jafethBM.ChakrayTesting.modelo;

public class direccion {

    private Long id;
    private String Nombre;
    private String Calle;
    private String CodigoPostal;

    public direccion(Long id, String nombre, String calle, String codigoPostal) {
        this.id = id;
        Nombre = nombre;
        Calle = calle;
        CodigoPostal = codigoPostal;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String nombre) {
        Nombre = nombre;
    }

    public String getCalle() {
        return Calle;
    }

    public void setCalle(String calle) {
        Calle = calle;
    }

    public String getCodigoPostal() {
        return CodigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        CodigoPostal = codigoPostal;
    }

}
