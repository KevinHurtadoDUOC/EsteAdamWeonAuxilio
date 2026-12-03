package cl.duoc.SonidoVivo_BackEnd.config;

import cl.duoc.SonidoVivo_BackEnd.model.Categoria;
import cl.duoc.SonidoVivo_BackEnd.model.Producto;
import cl.duoc.SonidoVivo_BackEnd.model.Rol;
import cl.duoc.SonidoVivo_BackEnd.model.Usuario;
import cl.duoc.SonidoVivo_BackEnd.repository.CategoriaRepository;
import cl.duoc.SonidoVivo_BackEnd.repository.ProductoRepository;
import cl.duoc.SonidoVivo_BackEnd.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarDatosIniciales(
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository,
            PasswordEncoder encoder) {

        return args -> {
            cargarUsuarioSiNoExiste(
                    usuarioRepository, encoder,
                    "Admin", "SonidoVivo", "admin@sonidovivo.cl", "Admin123",
                    Rol.ADMINISTRADOR, LocalDate.of(1990, 1, 15),
                    "Av. Providencia 1234", "Metropolitana", "Prefiero no indicar"
            );

            cargarUsuarioSiNoExiste(
                    usuarioRepository, encoder,
                    "Valeria", "Vendedora", "vendedor@sonidovivo.cl", "Vendedor123",
                    Rol.VENDEDOR, LocalDate.of(1994, 6, 20),
                    "Calle Valparaíso 450", "Valparaíso", "Femenino"
            );

            cargarUsuarioSiNoExiste(
                    usuarioRepository, encoder,
                    "Matías", "Cliente", "cliente@sonidovivo.cl", "Cliente123",
                    Rol.CLIENTE, LocalDate.of(1998, 10, 5),
                    "Pasaje Los Músicos 89", "Metropolitana", "Masculino"
            );

            List<String> nombresCategorias = List.of(
                    "Guitarras Acústicas",
                    "Guitarras Eléctricas",
                    "Bajos Eléctricos",
                    "Baterías",
                    "Teclados y Pianos",
                    "Amplificadores",
                    "Micrófonos",
                    "Pedales de Efectos",
                    "Accesorios",
                    "Estudio y Grabación"
            );

            Map<String, Categoria> categoriasPorNombre = new LinkedHashMap<>();
            for (String nombre : nombresCategorias) {
                Categoria categoria = categoriaRepository.findByNombreIgnoreCase(nombre)
                        .orElseGet(() -> categoriaRepository.save(new Categoria(null, nombre)));
                categoriasPorNombre.put(nombre, categoria);
            }

            List<SeedProducto> seedProductos = List.of(
                    new SeedProducto("GA001", "Guitarras Acústicas", "Guitarra Acústica Folk", "Yamaha", "F310", 8, 129990, "Tapa de abeto, aros y fondo de meranti. Ideal para iniciantes."),
                    new SeedProducto("GA002", "Guitarras Acústicas", "Guitarra Acústica Dreadnought", "Fender", "CD-60S", 5, 189990, "Tapa de abeto macizo, brazo de caoba. Sonido cálido y proyectado."),
                    new SeedProducto("GA003", "Guitarras Acústicas", "Guitarra Acústica Clásica 4/4", "Yamaha", "C40", 10, 89990, "Nailon, tapa de abeto. Ideal para estudio y flamenco."),
                    new SeedProducto("GA004", "Guitarras Acústicas", "Guitarra Electroacústica", "Takamine", "GN20CE", 3, 349990, "Pickup integrado, afinador incorporado."),
                    new SeedProducto("GA005", "Guitarras Acústicas", "Guitarra 3/4 Niños", "Yamaha", "JR1", 6, 79990, "Tamaño reducido para niños de 6 a 10 años."),
                    new SeedProducto("GE001", "Guitarras Eléctricas", "Guitarra Eléctrica Stratocaster", "Squier", "Affinity Strat", 5, 249990, "Cuerpo de álamo, mástil de arce, pastillas SSS."),
                    new SeedProducto("GE002", "Guitarras Eléctricas", "Guitarra Eléctrica Les Paul", "Epiphone", "Les Paul Std", 4, 329990, "Cuerpo caoba, tapa arce, pastillas humbucker."),
                    new SeedProducto("GE003", "Guitarras Eléctricas", "Guitarra Eléctrica SG", "Epiphone", "SG Standard", 3, 319990, "Cuerpo caoba, mástil caoba, 2 humbuckers."),
                    new SeedProducto("GE004", "Guitarras Eléctricas", "Guitarra Eléctrica Telecaster", "Squier", "Affinity Tele", 4, 239990, "Cuerpo álamo, clavijero vintage, 2 pastillas single."),
                    new SeedProducto("GE005", "Guitarras Eléctricas", "Guitarra Eléctrica Semi-hollow", "Epiphone", "ES-335", 2, 549990, "Semi-hueca, 2 humbuckers, ideal para jazz y blues."),
                    new SeedProducto("BA001", "Bajos Eléctricos", "Bajo Eléctrico 4 Cuerdas", "Squier", "Affinity PJ", 5, 299990, "Pickup PJ, cuerpo álamo, mástil arce."),
                    new SeedProducto("BA002", "Bajos Eléctricos", "Bajo Eléctrico Jazz Bass", "Fender", "Player Jazz", 2, 699990, "Alder body, 2 Alnico V Jazz single-coil."),
                    new SeedProducto("BA003", "Bajos Eléctricos", "Bajo Acústico 4 Cuerdas", "Yamaha", "APX700II", 2, 429990, "Electroacústico, afinador incorporado."),
                    new SeedProducto("BT001", "Baterías", "Batería Acústica 5 piezas", "Pearl", "Roadshow", 2, 599990, "Incluye stands, platillos y pedal de bombo."),
                    new SeedProducto("BT002", "Baterías", "Batería Electrónica 8 pads", "Roland", "TD-02KV", 2, 799990, "Módulo TD-02, 8 pads de goma, pedal hi-hat."),
                    new SeedProducto("BT003", "Baterías", "Caja Snare 14\"", "Pearl", "STE1450", 4, 89990, "Acero, 14x5\", 10 tensores."),
                    new SeedProducto("BT004", "Baterías", "Platillo Hi-Hat 14\"", "Zildjian", "A Series", 3, 149990, "Latón B20, sonido brillante y claro."),
                    new SeedProducto("BT005", "Baterías", "Platillo Crash 16\"", "Zildjian", "A Series", 3, 129990, "Latón B20, ataque rápido."),
                    new SeedProducto("TC001", "Teclados y Pianos", "Teclado Digital 61 teclas", "Yamaha", "PSR-E373", 4, 249990, "61 teclas sensibles al tacto, 622 voces."),
                    new SeedProducto("TC002", "Teclados y Pianos", "Piano Digital 88 teclas", "Yamaha", "P-45", 2, 499990, "88 teclas pesadas, 10 voces, pedal sustain incluido."),
                    new SeedProducto("TC003", "Teclados y Pianos", "Sintetizador 49 teclas", "Arturia", "MiniLab MKII", 5, 129990, "MIDI controller, 49 mini teclas."),
                    new SeedProducto("TC004", "Teclados y Pianos", "Teclado MIDI 88 teclas", "M-Audio", "Hammer 88", 2, 399990, "88 teclas martillo, sin sonidos propios."),
                    new SeedProducto("AM001", "Amplificadores", "Amplificador Guitarra 15W", "Fender", "Frontman 15G", 5, 99990, "15W, distorsión incorporada, entrada auxiliar."),
                    new SeedProducto("AM002", "Amplificadores", "Amplificador Guitarra 40W", "Marshall", "MG40GFX", 3, 299990, "40W, 4 canales, efectos digitales integrados."),
                    new SeedProducto("AM003", "Amplificadores", "Amplificador Bajo 100W", "Hartke", "HD100", 2, 449990, "100W, tweeter integrado, ecualizador de 4 bandas."),
                    new SeedProducto("AM004", "Amplificadores", "Amplificador Acústico 40W", "Fishman", "Loudbox Mini", 2, 499990, "60W, 2 canales, reverb y chorus incorporados."),
                    new SeedProducto("MI001", "Micrófonos", "Micrófono Dinámico Cardioide", "Shure", "SM58", 8, 149990, "Estándar industria para voz en vivo."),
                    new SeedProducto("MI002", "Micrófonos", "Micrófono Dinámico Instrumento", "Shure", "SM57", 6, 139990, "Ideal para captura de instrumentos y amplificadores."),
                    new SeedProducto("MI003", "Micrófonos", "Micrófono Condensador", "Audio-Tech.", "AT2020", 4, 199990, "Cardioide, XLR, ideal para grabación en estudio."),
                    new SeedProducto("MI004", "Micrófonos", "Micrófono USB de Condensador", "Blue", "Yeti", 5, 299990, "USB, 4 patrones polares, ideal para streaming y podcast."),
                    new SeedProducto("PE001", "Pedales de Efectos", "Pedal Distorsión", "Boss", "DS-1", 7, 79990, "Clásico pedal de distorsión, 3 controles."),
                    new SeedProducto("PE002", "Pedales de Efectos", "Pedal Reverb", "Boss", "RV-1", 4, 179990, "8 modos de reverb, control de shimmer."),
                    new SeedProducto("PE003", "Pedales de Efectos", "Pedal Multi-efectos", "Boss", "ME-80", 2, 349990, "Diseño tipo pedalboard, 8 efectos simultáneos."),
                    new SeedProducto("PE004", "Pedales de Efectos", "Pedal Tuner Cromático", "Boss", "TU-3", 8, 89990, "Afinador cromático, indicador de tono."),
                    new SeedProducto("PE005", "Pedales de Efectos", "Pedal Delay", "MXR", "Carbon Copy", 4, 179990, "Delay analógico cálido, tiempo 600ms."),
                    new SeedProducto("PE006", "Pedales de Efectos", "Pedal Overdrive", "Ibanez", "TS9", 6, 99990, "Tube Screamer clásico, sonido suave y orgánico."),
                    new SeedProducto("AC001", "Accesorios", "Cuerdas Guitarra Eléctrica 09-42", "Ernie Ball", "Super Slinky", 25, 8990, "Juego 6 cuerdas, calibre ligero."),
                    new SeedProducto("AC002", "Accesorios", "Cuerdas Guitarra Acústica 12-53", "Ernie Ball", "Earthwood", 20, 10990, "Bronce fósforo, sonido cálido."),
                    new SeedProducto("AC003", "Accesorios", "Cuerdas Bajo 45-105", "Ernie Ball", "Regular Slinky", 12, 14990, "Cuerdas de níquel enrollado, set 4 cuerdas."),
                    new SeedProducto("AC004", "Accesorios", "Púas de Guitarra x10 (0.73mm)", "Fender", "351", 50, 3990, "Celulosa, grosor medio."),
                    new SeedProducto("AC005", "Accesorios", "Capotraste Guitarra", "Dunlop", "Trigger", 15, 12990, "Capotraste de resorte, compatible 6 cuerdas."),
                    new SeedProducto("AC006", "Accesorios", "Afinador de Clip", "Snark", "SN-5", 20, 8990, "Afinador cromático de clip, pantalla giratoria."),
                    new SeedProducto("AC007", "Accesorios", "Cable Instrumento 3m", "Monster", "S100-I-3", 15, 12990, "Cable trenzado, conectores dorados, 3 metros."),
                    new SeedProducto("AC008", "Accesorios", "Cable Instrumento 6m", "Monster", "S100-I-6", 10, 17990, "Cable trenzado, conectores dorados, 6 metros."),
                    new SeedProducto("AC009", "Accesorios", "Soporte Guitarra de Piso", "Hercules", "GS302B", 12, 22990, "Soporte plegable con enganche automático."),
                    new SeedProducto("AC010", "Accesorios", "Soporte Guitarra de Pared", "Hercules", "WAH-202", 10, 18990, "Montaje a pared, enganche automático."),
                    new SeedProducto("ES001", "Estudio y Grabación", "Interfaz de Audio 2x2 USB", "Focusrite", "Scarlett Solo", 4, 149990, "1 entrada XLR+instrumento, 2 salidas, 24bit/192kHz."),
                    new SeedProducto("ES002", "Estudio y Grabación", "Auriculares de Estudio", "Audio-Tech", "ATH-M20x", 6, 79990, "Circumaurales, respuesta 15Hz-20kHz."),
                    new SeedProducto("ES003", "Estudio y Grabación", "Auriculares de Estudio Pro", "Audio-Tech", "ATH-M50x", 4, 219990, "Referencia de industria, sonido neutro y detallado."),
                    new SeedProducto("ES004", "Estudio y Grabación", "Monitor de Estudio 5''", "Yamaha", "HS5", 2, 349990, "Altavoz activo, respuesta plana, ideal mezcla."),
                    new SeedProducto("ES005", "Estudio y Grabación", "Pop Filter para Micrófono", "Sennheiser", "MZP 40", 8, 14990, "Doble malla, brazo flexible con clip.")
            );

            for (SeedProducto seed : seedProductos) {
                if (!productoRepository.existsById(seed.id())) {
                    Categoria categoria = categoriasPorNombre.get(seed.categoria());
                    Producto producto = new Producto(
                            seed.id(),
                            seed.nombre(),
                            seed.marca(),
                            seed.modelo(),
                            seed.stock(),
                            seed.precio(),
                            seed.descripcion(),
                            categoria
                    );
                    productoRepository.save(producto);
                }
            }
        };
    }

    private void cargarUsuarioSiNoExiste(
            UsuarioRepository repository,
            PasswordEncoder encoder,
            String nombre,
            String apellido,
            String email,
            String password,
            Rol rol,
            LocalDate fechaNacimiento,
            String direccion,
            String region,
            String genero) {

        if (!repository.existsByEmail(email)) {
            Usuario usuario = new Usuario();
            usuario.setNombre(nombre);
            usuario.setApellido(apellido);
            usuario.setEmail(email);
            usuario.setPassword(encoder.encode(password));
            usuario.setRol(rol);
            usuario.setFechaNacimiento(fechaNacimiento);
            usuario.setDireccion(direccion);
            usuario.setRegion(region);
            usuario.setGenero(genero);
            usuario.setActivo(true);
            repository.save(usuario);
        }
    }

    private record SeedProducto(
            String id,
            String categoria,
            String nombre,
            String marca,
            String modelo,
            Integer stock,
            Integer precio,
            String descripcion) {
    }
}
