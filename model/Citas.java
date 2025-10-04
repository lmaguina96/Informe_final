package model;

import java.sql.Time;
import java.util.Date;

public class Citas {
    private int idCita;
    private int idMascota;
    private Date fechaCita;
    private Time horaCita;
    private String motivo;
    private String estado;

    // --- CONSTRUCTORES ---
    public Citas() {}

    public Citas(int idCita, int idMascota, Date fechaCita, Time horaCita, String motivo, String estado) {
        this.idCita = idCita;
        this.idMascota = idMascota;
        this.fechaCita = fechaCita;
        this.horaCita = horaCita;
        this.motivo = motivo;
        this.estado = estado;
    }

    // --- GETTERS Y SETTERS ---
    public int getIdCita() { return idCita; }
    public void setIdCita(int idCita) { this.idCita = idCita; }
    public int getIdMascota() { return idMascota; }
    public void setIdMascota(int idMascota) { this.idMascota = idMascota; }
    public Date getFechaCita() { return fechaCita; }
    public void setFechaCita(Date fechaCita) { this.fechaCita = fechaCita; }
    public Time getHoraCita() { return horaCita; }
    public void setHoraCita(Time horaCita) { this.horaCita = horaCita; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}