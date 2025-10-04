package model;

import java.util.Date;

/**
 * Clase que representa la entidad Mascota en el sistema VetSys.
 * Corresponde a la tabla `mascotas` de la base de datos.
 * Cada mascota está asociada a un dueño.
 */
public class Mascotas {

    private int idMascota;
    private int idDueno; // Llave foránea para relacionarla con su dueño
    private String nombre;
    private String especie;
    private String raza;
    private String color;
    private Date fechaNacimiento; // Usamos java.util.Date para manejar la fecha

    // --- CONSTRUCTORES ---

    /**
     * Constructor vacío.
     */
    public Mascotas() {
    }

    /**
     * Constructor con todos los campos para crear un nuevo objeto Mascota.
     * @param idMascota       ID de la mascota (autoincremental en la BD)
     * @param idDueno         ID del dueño al que pertenece
     * @param nombre          Nombre de la mascota
     * @param especie         Especie (ej. "Canino", "Felino")
     * @param raza            Raza de la mascota
     * @param color           Color del pelaje
     * @param fechaNacimiento Fecha de nacimiento de la mascota
     */
    public Mascotas(int idMascota, int idDueno, String nombre, String especie, String raza, String color, Date fechaNacimiento) {
        this.idMascota = idMascota;
        this.idDueno = idDueno;
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.color = color;
        this.fechaNacimiento = fechaNacimiento;
    }

    // --- GETTERS Y SETTERS ---
    // Métodos para acceder y modificar los atributos privados de la clase.

    public int getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(int idMascota) {
        this.idMascota = idMascota;
    }

    public int getIdDueno() {
        return idDueno;
    }

    public void setIdDueno(int idDueno) {
        this.idDueno = idDueno;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }
}
