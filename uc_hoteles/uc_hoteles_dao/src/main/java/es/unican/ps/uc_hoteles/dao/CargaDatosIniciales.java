package es.unican.ps.uc_hoteles.dao;

import java.util.List;

import es.unican.ps.uc_hoteles.common.dao.IHotelDAO;
import es.unican.ps.uc_hoteles.common.domain.Categoria;
import es.unican.ps.uc_hoteles.common.domain.Habitacion;
import es.unican.ps.uc_hoteles.common.domain.Hotel;
import es.unican.ps.uc_hoteles.common.domain.TipoHabitacion;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

/**
 * Carga hoteles y habitaciones iniciales de prueba en la
 * base de datos al arrancar la aplicacion. Solo inserta cada
 * hotel si todavia no existe en la base de datos.
 */
@Singleton
@Startup
public class CargaDatosIniciales {

    @EJB
    private IHotelDAO hotelDAO;

    @PostConstruct
    public void inicializarDatos() {
        List<Hotel> hotelesIniciales = List.of(
                // --- Hoteles en Santander (todas las categorias para facilitar filtros) ---
                crearHotel(
                        "Gran Hotel Sardinero",
                        "Plaza de Italia, 1",
                        "Santander",
                        Categoria.FIVE_STARS,
                        List.of(
                                new Habitacion(145.0, 6, TipoHabitacion.DOBLE),
                                new Habitacion(210.0, 4, TipoHabitacion.JUNIOR_SUITE),
                                new Habitacion(320.0, 2, TipoHabitacion.SUITE)
                        )
                ),
                crearHotel(
                        "Hotel Bahía Santander",
                        "Calle Cádiz, 22",
                        "Santander",
                        Categoria.FOUR_STARS,
                        List.of(
                                new Habitacion(85.0, 5, TipoHabitacion.INDIVIDUAL),
                                new Habitacion(120.0, 8, TipoHabitacion.DOBLE),
                                new Habitacion(175.0, 3, TipoHabitacion.JUNIOR_SUITE)
                        )
                ),
                crearHotel(
                        "Hotel Santemar",
                        "Calle Joaquín Costa, 28",
                        "Santander",
                        Categoria.FOUR_STARS,
                        List.of(
                                new Habitacion(90.0, 4, TipoHabitacion.INDIVIDUAL),
                                new Habitacion(130.0, 10, TipoHabitacion.DOBLE),
                                new Habitacion(260.0, 2, TipoHabitacion.SUITE)
                        )
                ),
                crearHotel(
                        "Hotel Ciudad de Santander",
                        "Avenida de los Castros, 45",
                        "Santander",
                        Categoria.THREE_STARS,
                        List.of(
                                new Habitacion(65.0, 6, TipoHabitacion.INDIVIDUAL),
                                new Habitacion(95.0, 8, TipoHabitacion.DOBLE)
                        )
                ),
                crearHotel(
                        "Hostal Costa Cantábrica",
                        "Calle Burgos, 14",
                        "Santander",
                        Categoria.TWO_STARS,
                        List.of(
                                new Habitacion(45.0, 2, TipoHabitacion.INDIVIDUAL),
                                new Habitacion(70.0, 3, TipoHabitacion.DOBLE)
                        )
                ),
                crearHotel(
                        "Pensión Puerto Chico",
                        "Calle Hernán Cortés, 8",
                        "Santander",
                        Categoria.ONE_STAR,
                        List.of(
                                new Habitacion(35.0, 4, TipoHabitacion.INDIVIDUAL),
                                new Habitacion(55.0, 3, TipoHabitacion.DOBLE)
                        )
                ),
                // --- Hoteles en Madrid ---
                crearHotel(
                        "Hotel Gran Vía Palace",
                        "Gran Vía, 42",
                        "Madrid",
                        Categoria.FIVE_STARS,
                        List.of(
                                new Habitacion(190.0, 10, TipoHabitacion.DOBLE),
                                new Habitacion(280.0, 5, TipoHabitacion.JUNIOR_SUITE),
                                new Habitacion(450.0, 3, TipoHabitacion.SUITE)
                        )
                ),
                crearHotel(
                        "Hotel Retiro Centro",
                        "Calle Alcalá, 118",
                        "Madrid",
                        Categoria.THREE_STARS,
                        List.of(
                                new Habitacion(80.0, 5, TipoHabitacion.INDIVIDUAL),
                                new Habitacion(115.0, 7, TipoHabitacion.DOBLE)
                        )
                ),
                // --- Hotel en Bilbao ---
                crearHotel(
                        "Hotel Miramar Bilbao",
                        "Alameda Mazarredo, 30",
                        "Bilbao",
                        Categoria.FOUR_STARS,
                        List.of(
                                new Habitacion(95.0, 4, TipoHabitacion.INDIVIDUAL),
                                new Habitacion(135.0, 6, TipoHabitacion.DOBLE),
                                new Habitacion(195.0, 2, TipoHabitacion.JUNIOR_SUITE)
                        )
                )
        );

        for (Hotel hotel : hotelesIniciales) {
            hotelDAO.anhadeHotel(hotel);
        }
    }

    private Hotel crearHotel(String nombre, String direccion, String localidad,
                             Categoria categoria, List<Habitacion> habitaciones) {
        Hotel h = new Hotel();
        h.setNombre(nombre);
        h.setDireccion(direccion);
        h.setLocalidad(localidad);
        h.setCategoria(categoria);
        h.getHabitaciones().addAll(habitaciones);
        return h;
    }
}
