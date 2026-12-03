package es.unican.ps.uc_hoteles.web;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import es.unican.ps.uc_hoteles.common.business.IGestionHoteles;
import es.unican.ps.uc_hoteles.common.business.IGestionReservasUsuario;
import es.unican.ps.uc_hoteles.common.domain.Categoria;
import es.unican.ps.uc_hoteles.common.domain.Habitacion;
import es.unican.ps.uc_hoteles.common.domain.Hotel;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named
@SessionScoped
public class ReservaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private IGestionReservasUsuario gestionReservas;

    @EJB
    private IGestionHoteles gestionHoteles;

    private String localidad;
    private Categoria categoria;
    private Date fechaEntrada;
    private Date fechaSalida;
    private List<Hotel> hoteles = new ArrayList<>();
    private List<Habitacion> habitacionesDisponibles = new ArrayList<>();

    /*
     * Obtiene los hoteles en funcion de la localidad y la categoria
     */
    public void buscarHoteles() {
        hoteles.clear();
        if (localidad == null || localidad.isBlank()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN,
                            "Introduce una localidad para buscar hoteles.", null));
            return;
        }

        List<Hotel> hotelesBusq = gestionReservas.buscarHotelPorLocalidad(localidad.trim());
        for (Hotel h : hotelesBusq) {
            if (categoria == null || h.getCategoria() == categoria) {
                hoteles.add(h);
            }
        }
    }

    /*
     * Inicia la reserva en el hotel seleccionado validando las fechas
     */
    public String iniciarReserva(Hotel hotel) {
        LocalDate entrada = toLocalDate(fechaEntrada);
        LocalDate salida = toLocalDate(fechaSalida);

        if (entrada == null || salida == null || !entrada.isBefore(salida)) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "La fecha de entrada debe ser anterior a la fecha de salida.", null));
            return null;
        }

        habitacionesDisponibles = gestionReservas.iniciarReserva(hotel, entrada, salida);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                        "Reserva iniciada en " + hotel.getNombre()
                                + " (" + habitacionesDisponibles.size() + " tipos de habitación disponibles).",
                        null));
        return null;
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Date getFechaEntrada() {
        return fechaEntrada;
    }

    public void setFechaEntrada(Date fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public Date getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(Date fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public List<Hotel> getHoteles() {
        return hoteles;
    }

    public void setHoteles(List<Hotel> hoteles) {
        this.hoteles = hoteles;
    }

    public List<Habitacion> getHabitacionesDisponibles() {
        return habitacionesDisponibles;
    }

    public void setHabitacionesDisponibles(List<Habitacion> habitacionesDisponibles) {
        this.habitacionesDisponibles = habitacionesDisponibles;
    }
}
