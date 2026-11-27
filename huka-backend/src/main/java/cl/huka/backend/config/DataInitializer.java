package cl.huka.backend.config;

import cl.huka.backend.model.Cabana;
import cl.huka.backend.model.Rol;
import cl.huka.backend.model.Usuario;
import cl.huka.backend.repository.CabanaRepository;
import cl.huka.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

/** Carga datos iniciales la primera vez que se levanta la aplicación. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner datosIniciales(UsuarioRepository usuarios, CabanaRepository cabanas, PasswordEncoder encoder,
                                     @Value("${huka.admin.email}") String adminEmail,
                                     @Value("${huka.admin.password}") String adminPass,
                                     @Value("${huka.admin.nombre}") String adminNombre) {
        return args -> {
            if (!usuarios.existsByEmail(adminEmail)) {
                Usuario admin = new Usuario();
                admin.setNombre(adminNombre);
                admin.setEmail(adminEmail);
                admin.setPassword(encoder.encode(adminPass));
                admin.setRol(Rol.ADMIN);
                usuarios.save(admin);
            }
            if (cabanas.count() == 0) {
                cabanas.save(cabana("roble", "Cabaña Roble", "2 a 4 personas", 4, 60000,
                        "Equipada con chimenea, cocina completa y vista panorámica al bosque.",
                        "https://images.trvl-media.com/lodging/10000000/9410000/9403000/9402924/0d5d05c4.jpg?impolicy=fcrop&w=578&h=578",
                        List.of("wifi", "tv", "chimenea", "cocina")));
                cabanas.save(cabana("araucaria", "Cabaña Araucaria", "4 a 6 personas", 6, 85000,
                        "Incluye tinaja de agua caliente privada, terraza espaciosa y parrilla.",
                        "https://www.monteverdepucon.cl/wp-content/uploads/2019/01/Caban%CC%83a-3-dormitorios-4-o-5-hue%CC%81spedes-Monte-Verde-Puco%CC%81n-1-1.jpg",
                        List.of("wifi", "tv", "tinaja", "parrilla")));
                cabanas.save(cabana("arrayan", "Cabaña Arrayán", "Familia grande, hasta 8 personas", 8, 120000,
                        "Dos pisos, 3 dormitorios, estacionamiento privado y acceso directo al río.",
                        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ3tkGqb2hIK-qRfpOx8dC0Vh4Uk0qcPUumFzOrizFzlWJyrU27PIqNnord&s=10",
                        List.of("wifi", "tv", "cocina", "estacionamiento")));
            }
        };
    }

    private Cabana cabana(String codigo, String nombre, String capacidad, int max, int precio,
                          String descripcion, String imagen, List<String> servicios) {
        Cabana c = new Cabana();
        c.setCodigo(codigo);
        c.setNombre(nombre);
        c.setCapacidad(capacidad);
        c.setMaxHuespedes(max);
        c.setPrecio(precio);
        c.setDescripcion(descripcion);
        c.setImagen(imagen);
        c.setServicios(new ArrayList<>(servicios));
        return c;
    }
}
