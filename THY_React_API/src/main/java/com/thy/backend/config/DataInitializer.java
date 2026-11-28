package com.thy.backend.config;

import com.thy.backend.model.Producto;
import com.thy.backend.model.Rol;
import com.thy.backend.model.Usuario;
import com.thy.backend.repository.ProductoRepository;
import com.thy.backend.repository.RolRepository;
import com.thy.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Rol rolCliente = crearRolSiNoExiste("ROLE_CLIENTE");
        Rol rolAdmin = crearRolSiNoExiste("ROLE_ADMIN");

        if (!usuarioRepository.existsByCorreo("admin@thy.cl")) {
            Usuario admin = new Usuario(
                    "Administrador",
                    "Sistema",
                    "admin@thy.cl",
                    "11111111-1",
                    "+56 9 1111 1111",
                    passwordEncoder.encode("admin123")
            );
            admin.getRoles().add(rolAdmin);
            usuarioRepository.save(admin);
        }

        if (!usuarioRepository.existsByCorreo("cliente@thy.cl")) {
            Usuario cliente = new Usuario(
                    "Cliente",
                    "Demo",
                    "cliente@thy.cl",
                    "22222222-2",
                    "+56 9 2222 2222",
                    passwordEncoder.encode("cliente123")
            );
            cliente.getRoles().add(rolCliente);
            usuarioRepository.save(cliente);
        }

        if (productoRepository.count() == 0) {
            seedTerritoriosIniciales();
        }
    }

    private Rol crearRolSiNoExiste(String nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(new Rol(nombre)));
    }

    private void seedTerritoriosIniciales() {
        List<Producto> iniciales = List.of(
                new Producto(
                        "Suiza Alpina",
                        "Un territorio caracterizado por su estabilidad económica y geopolítica incomparable. Adquirir soberanía en la región alpina suiza ofrece beneficios fiscales excepcionales, privacidad garantizada y un entorno natural majestuoso.",
                        18500000.0,
                        41285.0,
                        8720000L,
                        "Soberania Total",
                        "Alta Plusvalia",
                        "/img/territorio_suiza.jpg",
                        "Suiza Alpina",
                        List.of(
                                "Economía: Uno de los centros financieros más robustos a nivel mundial.",
                                "Política: Historial comprobado de neutralidad y estabilidad sociopolítica.",
                                "Ubicación: Corazón estratégico del continente europeo.",
                                "Infraestructura: Redes de transporte y tecnología de punta."
                        ),
                        true,
                        false,
                        10
                ),
                new Producto(
                        "Principado de Monaco",
                        "Con solo 2 km², Mónaco concentra más riqueza por metro cuadrado que cualquier otro lugar del planeta. Ubicación privilegiada en la Riviera con régimen fiscal privilegiado.",
                        28000000.0,
                        2.08,
                        39000L,
                        "Costa Riviera",
                        "Exclusivo",
                        "/img/territorio_monaco.jpg",
                        "Principado de Monaco",
                        List.of(
                                "Economía: Exención de impuestos sobre la renta para residentes soberanos.",
                                "Seguridad: Uno de los estándares policiales y de seguridad más elevados del planeta.",
                                "Exclusividad: Epicentro internacional de yates, alta sociedad y eventos de élite.",
                                "Marina: Salida directa y privilegiada al mar Mediterráneo."
                        ),
                        true,
                        false,
                        10
                ),
                new Producto(
                        "Islandia Boreal",
                        "Líder global en sustentabilidad y generación energética 100% renovable. Territorio indómito con volcanes, géiseres, glaciares y un potencial geotérmico incalculable.",
                        14200000.0,
                        103000.0,
                        376000L,
                        "Geotermica",
                        "Sustentable",
                        "/img/territorio_islandia.jpg",
                        "Islandia Boreal",
                        List.of(
                                "Energía: 100% de electricidad y calefacción generadas por fuentes limpias.",
                                "Naturaleza: Paisajes volcánicos únicos, cascadas y auroras boreales constantes.",
                                "Pureza: Reservas de agua glacial de la mayor pureza microbiológica mundial.",
                                "Tecnología: Emplazamiento predilecto para datacenters ecológicos por refrigeración natural."
                        ),
                        true,
                        false,
                        10
                ),
                new Producto(
                        "Atolon de Seychelles",
                        "Archipiélago paradisíaco en el corazón del océano Índico con playas de arenas blancas reconocidas en el mundo entero, reservas de coral protegidas y máxima privacidad.",
                        11800000.0,
                        459.0,
                        107000L,
                        "Exclusivo",
                        "Temporada",
                        "/img/territorio_seychelles.jpg",
                        "Atolon de Seychelles",
                        List.of(
                                "Biodiversidad: Santuario ecológico con especies botánicas y marinas únicas.",
                                "Clima: Temperatura tropical paradisíaca estable durante todo el año.",
                                "Privacidad: Islas y atolones vírgenes para residencias privadas de ultralujo.",
                                "Plusvalía: Alta demanda de concesiones turísticas de alto estándar internacional."
                        ),
                        false,
                        true,
                        10
                ),
                new Producto(
                        "Nueva Zelanda Austral",
                        "Soberanía sobre una de las naciones más pacíficas, transparentes y sustentables del hemisferio sur. Destacada por su avanzada agricultura, biodiversidad y aislamiento geopolítico seguro.",
                        16900000.0,
                        268021.0,
                        5100000L,
                        "Reserva Natural",
                        "Alta Plusvalia",
                        "/img/territorio_nz.jpg",
                        "Nueva Zelanda Austral",
                        List.of(
                                "Geopolítica: Óptima distancia estratégica de tensiones y conflictos mundiales.",
                                "Agroindustria: Campos de alta productividad, ganadería regenerativa y viñedos.",
                                "Institucionalidad: Máximos índices de transparencia legal y respeto a la propiedad.",
                                "Ecosistemas: Cordilleras, fiordos y lagos protegidos de belleza sin igual."
                        ),
                        false,
                        false,
                        10
                ),
                new Producto(
                        "Republica de Singapur",
                        "El principal centro financiero y logístico de Asia-Pacífico. Territorio hiperconectado con infraestructuras futuristas y dominio de rutas comerciales de alto tonelaje marítimo y aéreo.",
                        32000000.0,
                        734.0,
                        5600000L,
                        "Hub Financiero",
                        "Estrategico",
                        "/img/territorio_singapur.jpg",
                        "Republica de Singapur",
                        List.of(
                                "Comercio: Uno de los puertos comerciales de mayor volumen del mundo.",
                                "Finanzas: Sede regional de los fondos soberanos e instituciones bancarias más influyentes.",
                                "Smart Territory: Red digital y de telecomunicaciones con tecnología de última generación.",
                                "Seguridad Jurídica: Sistema legal eficiente y favorable para el crecimiento de capital."
                        ),
                        true,
                        false,
                        10
                ),
                new Producto(
                        "Fiordos de Noruega",
                        "Nación pionera en bienestar humano, sostenibilidad y solidez fiscal. Sus majestuosos fiordos albergan reservas energéticas limpias, soberanía alimentaria y uno de los mayores fondos soberanos del planeta.",
                        19400000.0,
                        385207.0,
                        5400000L,
                        "Alta Plusvalia",
                        "Sustentable",
                        "/img/territorio_noruega.jpg",
                        "Fiordos de Noruega",
                        List.of(
                                "Fondo Soberano: Respaldo financiero público extraordinario y estable.",
                                "Energía: Matriz hidroeléctrica limpia y renovable con excedentes exportables.",
                                "Índice de Desarrollo: Reconocida sistemáticamente en la cima del IDH mundial.",
                                "Patrimonio: Territorios costeros y glaciares protegidos de incalculable valor ambiental."
                        ),
                        false,
                        false,
                        10
                ),
                new Producto(
                        "Groenlandia Artica",
                        "La mayor isla del globo terráqueo y la nueva frontera de inversión geopolítica. Concentra los más ricos yacimientos vírgenes de tierras raras y domina la apertura de las rutas de navegación árticas.",
                        9750000.0,
                        2166086.0,
                        56500L,
                        "Estrategico",
                        "Oferta Especial",
                        "/img/territorio_groenlandia.jpg",
                        "Groenlandia Artica",
                        List.of(
                                "Tierras Raras: Depósitos minerales críticos para las industrias del futuro y baterías.",
                                "Paso Marítimo: Dominio geográfico sobre las rutas de navegación árticas en expansión.",
                                "Extensión: Gran reserva territorial con proyección de crecimiento exponencial.",
                                "Exclusividad: Una de las adquisiciones soberanas más ambiciosas de la era moderna."
                        ),
                        false,
                        true,
                        10
                )
        );
        productoRepository.saveAll(iniciales);
    }
}
