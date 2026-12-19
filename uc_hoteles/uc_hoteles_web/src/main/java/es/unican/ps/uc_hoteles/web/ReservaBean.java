package es.unican.ps.uc_hoteles.web;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import es.unican.ps.uc_hoteles.common.business.IGestionReservasUsuario;
import es.unican.ps.uc_hoteles.common.domain.Categoria;
import es.unican.ps.uc_hoteles.common.domain.DatosCliente;
import es.unican.ps.uc_hoteles.common.domain.DatosPago;
import es.unican.ps.uc_hoteles.common.domain.Habitacion;
import es.unican.ps.uc_hoteles.common.domain.Hotel;
import es.unican.ps.uc_hoteles.common.domain.LineaReserva;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

@Named
@SessionScoped
public class ReservaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private IGestionReservasUsuario gestionReservas;

    private Hotel hotelSeleccionado;
    private String localidad;
    private Categoria categoria;
    private Date fechaEntrada;
    private Date fechaSalida;
    private List<Hotel> hoteles = new ArrayList<>();
    private List<Habitacion> habitacionesDisponibles = new ArrayList<>();
    private List<LineaReserva> lineas = new ArrayList<>();
    private DatosCliente datosCliente = new DatosCliente();
    private DatosPago datosPago = new DatosPago();
    private double importe;
    private int idReservaConfirmada;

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

        hotelSeleccionado = hotel;
        habitacionesDisponibles = gestionReservas.iniciarReserva(hotel, entrada, salida);

        if (habitacionesDisponibles == null || habitacionesDisponibles.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN,
                            "No hay habitaciones disponibles en " + hotel.getNombre() + " para esas fechas.", null));
            return null;
        }

        lineas.clear();
        for (Habitacion h : habitacionesDisponibles) {
            lineas.add(new LineaReserva(0, h));
        }

        return "seleccionHabitacion.xhtml?faces-redirect=true";
    }

    /*
     * Pide los datos del cliente para efectuar la reserva
     */
    public String pideDatosCliente() {
        boolean alguna = false;

        // Compueba que hayan habitaciones disponibles
        for (LineaReserva l : lineas) {
            if (l.getNumHabitaciones() > l.getHabitacion().getDisponibles()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "No hay suficientes habitaciones disponibles de tipo " + l.getHabitacion().getTipo(),
                                null));
                return null;
            }
            if (l.getNumHabitaciones() > 0) {
                alguna = true;
            }
        }

        //Avisa si no se ha seleccionado ninguna habitacion
        if (!alguna) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN,
                            "Debes seleccionar al menos una habitación.", null));
            return null;
        }

        // Añadimos la reserva
        importe = 0.0;
        for (LineaReserva l : lineas) {
            if (l.getNumHabitaciones() > 0) {
                importe = gestionReservas.anhadirHabitacion(l.getHabitacion(), l.getNumHabitaciones());
            }
        }

        return "datosReserva.xhtml?faces-redirect=true";
    }

    /*
     * Confirma la reserva
     */
    public String confirmarReserva() {
        idReservaConfirmada = gestionReservas.confirmarReserva(datosCliente, datosPago);
        if (idReservaConfirmada == -2) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "El tiempo de reserva (10 minutos) ha expirado.", null));
            return null;
        }
        if (idReservaConfirmada < 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "No se ha podido confirmar la reserva.", null));
            return null;
        }

        return "confirmacionReserva.xhtml?faces-redirect=true";
    }

    /*
     * Cancela la reserva
     */
    public String cancelarReserva() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "buscaHoteles.xhtml?faces-redirect=true";
    }

    /*
     * Cierra la sesion del gerente, y redirige a la pagina principal
     */
    public String cerrarSesion() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        HttpServletRequest request = (HttpServletRequest) facesContext.getExternalContext().getRequest();
        try {
            request.logout();
        } catch (ServletException e) {
            // No habia sesion
        }
        facesContext.getExternalContext().invalidateSession();
        return "/buscaHoteles.xhtml?faces-redirect=true";
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public Hotel getHotelSeleccionado() {
        return hotelSeleccionado;
    }

    public void setHotelSeleccionado(Hotel hotelSeleccionado) {
        this.hotelSeleccionado = hotelSeleccionado;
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

    public List<LineaReserva> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaReserva> lineas) {
        this.lineas = lineas;
    }

    public DatosCliente getDatosCliente() {
        return datosCliente;
    }

    public void setDatosCliente(DatosCliente datosCliente) {
        this.datosCliente = datosCliente;
    }

    public DatosPago getDatosPago() {
        return datosPago;
    }

    public void setDatosPago(DatosPago datosPago) {
        this.datosPago = datosPago;
    }

    public double getImporte() {
        return importe;
    }

    public void setImporte(double importe) {
        this.importe = importe;
    }

    public int getIdReservaConfirmada() {
        return idReservaConfirmada;
    }

    public void setIdReservaConfirmada(int idReservaConfirmada) {
        this.idReservaConfirmada = idReservaConfirmada;
    }
}
