package com.thy.backend.config;

import com.thy.backend.model.ArticuloBlog;
import com.thy.backend.model.CarouselSlide;
import com.thy.backend.model.Rol;
import com.thy.backend.model.Territorio;
import com.thy.backend.model.Transaccion;
import com.thy.backend.model.Usuario;
import com.thy.backend.repository.ArticuloBlogRepository;
import com.thy.backend.repository.CarouselSlideRepository;
import com.thy.backend.repository.RolRepository;
import com.thy.backend.repository.TerritorioRepository;
import com.thy.backend.repository.TransaccionRepository;
import com.thy.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Inicializador automatico al arrancar Spring Boot.
 * Carga en PostgreSQL los roles, el usuario administrador, las diapositivas del carrusel,
 * los 8 territorios iniciales, los 6 articulos del blog y las 4 transacciones base si estan vacios.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TerritorioRepository territorioRepository;
    private final ArticuloBlogRepository articuloBlogRepository;
    private final TransaccionRepository transaccionRepository;
    private final CarouselSlideRepository carouselSlideRepository;

    public DataInitializer(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            TerritorioRepository territorioRepository,
            ArticuloBlogRepository articuloBlogRepository,
            TransaccionRepository transaccionRepository,
            CarouselSlideRepository carouselSlideRepository
    ) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.territorioRepository = territorioRepository;
        this.articuloBlogRepository = articuloBlogRepository;
        this.transaccionRepository = transaccionRepository;
        this.carouselSlideRepository = carouselSlideRepository;
    }

    @Override
    public void run(String... args) {
        inicializarRolesYAdmin();
        inicializarCarrusel();
        inicializarTerritorios();
        inicializarBlog();
        inicializarTransacciones();
    }

    /** Crea los roles ROLE_CLIENTE y ROLE_ADMIN junto con la cuenta admin@twy.cl */
    private void inicializarRolesYAdmin() {
        crearRolSiNoExiste("ROLE_CLIENTE");
        Rol rolAdmin = crearRolSiNoExiste("ROLE_ADMIN");

        if (!usuarioRepository.existsByCorreo("admin@twy.cl")) {
            Usuario admin = new Usuario(
                    "Administrador",
                    "TWY",
                    "admin@twy.cl",
                    "11111111-1",
                    "+56 9 0000 0000",
                    passwordEncoder.encode("admin123")
            );
            admin.getRoles().add(rolAdmin);
            usuarioRepository.save(admin);
        }
    }

    private Rol crearRolSiNoExiste(String nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(new Rol(nombre)));
    }

    /** Siembra las 3 diapositivas del carrusel principal (Hero) en PostgreSQL */
    private void inicializarCarrusel() {
        if (carouselSlideRepository.count() > 0) return;

        List<CarouselSlide> slides = List.of(
                new CarouselSlide(
                        "Adquiere tu soberanía territorial",
                        "Aprovecha la oportunidad de ser dueño y soberano de los territorios más codiciados del planeta tierra.",
                        "Ver productos",
                        "/img/territorio_suiza.jpg",
                        "Suiza Alpina"
                ),
                new CarouselSlide(
                        "Territorios Exclusivos",
                        "Descubre naciones con alta plusvalía internacional y recursos estratégicos listos para transferir.",
                        "Explorar catálogo",
                        "/img/territorio_monaco.jpg",
                        "Principado de Mónaco"
                ),
                new CarouselSlide(
                        "Ofertas Destacadas",
                        "Revisa las mejores oportunidades del mes con facilidades de financiamiento global.",
                        "Ver ofertas",
                        "/img/territorio_singapur.jpg",
                        "República de Singapur"
                )
        );

        carouselSlideRepository.saveAll(slides);
    }

    /** Siembra los 8 territorios iniciales en la tabla territorios */
    private void inicializarTerritorios() {
        if (territorioRepository.count() > 0) return;

        List<Territorio> iniciales = List.of(
                new Territorio(
                        "Suiza Alpina", "41,285 km²", 41285.0, "8.7M hab.", 8720000L,
                        "$18,500,000", 18500000.0, "Soberania Total", "Alta Plusvalia",
                        "/img/territorio_suiza.jpg",
                        "Un territorio caracterizado por su estabilidad económica y geopolítica incomparable. Adquirir soberanía en la región alpina suiza ofrece beneficios fiscales excepcionales, privacidad garantizada y un entorno natural majestuoso.",
                        List.of(
                                "Economía: Uno de los centros financieros más robustos a nivel mundial.",
                                "Política: Historial comprobado de neutralidad y estabilidad sociopolítica.",
                                "Ubicación: Corazón estratégico del continente europeo.",
                                "Infraestructura: Redes de transporte y tecnología de punta."
                        ),
                        true, false
                ),
                new Territorio(
                        "Principado de Monaco", "2.08 km²", 2.08, "39,000 hab.", 39000L,
                        "$28,000,000", 28000000.0, "Costa Riviera", "Exclusivo",
                        "/img/territorio_monaco.jpg",
                        "Con solo 2 km², Mónaco concentra más riqueza por metro cuadrado que cualquier otro lugar del planeta. Ubicación privilegiada en la Riviera con régimen fiscal privilegiado.",
                        List.of(
                                "Economía: Exención de impuestos sobre la renta para residentes soberanos.",
                                "Seguridad: Uno de los estándares policiales y de seguridad más elevados del planeta.",
                                "Exclusividad: Epicentro internacional de yates, alta sociedad y eventos de élite.",
                                "Marina: Salida directa y privilegiada al mar Mediterráneo."
                        ),
                        true, false
                ),
                new Territorio(
                        "Islandia Boreal", "103,000 km²", 103000.0, "376,000 hab.", 376000L,
                        "$14,200,000", 14200000.0, "Geotermica", "Sustentable",
                        "/img/territorio_islandia.jpg",
                        "Líder global en sustentabilidad y generación energética 100% renovable. Territorio indómito con volcanes, géiseres, glaciares y un potencial geotérmico incalculable.",
                        List.of(
                                "Energía: 100% de electricidad y calefacción generadas por fuentes limpias.",
                                "Naturaleza: Paisajes volcánicos únicos, cascadas y auroras boreales constantes.",
                                "Pureza: Reservas de agua glacial de la mayor pureza microbiológica mundial.",
                                "Tecnología: Emplazamiento predilecto para datacenters ecológicos por refrigeración natural."
                        ),
                        true, false
                ),
                new Territorio(
                        "Atolon de Seychelles", "459 km²", 459.0, "107,000 hab.", 107000L,
                        "$11,800,000", 11800000.0, "Exclusivo", "Temporada",
                        "/img/territorio_seychelles.jpg",
                        "Archipiélago paradisíaco en el corazón del océano Índico con playas de arenas blancas reconocidas en el mundo entero, reservas de coral protegidas y máxima privacidad.",
                        List.of(
                                "Biodiversidad: Santuario ecológico con especies botánicas y marinas únicas.",
                                "Clima: Temperatura tropical paradisíaca estable durante todo el año.",
                                "Privacidad: Islas y atolones vírgenes para residencias privadas de ultralujo.",
                                "Plusvalía: Alta demanda de concesiones turísticas de alto estándar internacional."
                        ),
                        false, true
                ),
                new Territorio(
                        "Nueva Zelanda Austral", "268,021 km²", 268021.0, "5.1M hab.", 5100000L,
                        "$16,900,000", 16900000.0, "Reserva Natural", "Alta Plusvalia",
                        "/img/territorio_nz.jpg",
                        "Soberanía sobre una de las naciones más pacíficas, transparentes y sustentables del hemisferio sur. Destacada por su avanzada agricultura, biodiversidad y aislamiento geopolítico seguro.",
                        List.of(
                                "Geopolítica: Óptima distancia estratégica de tensiones y conflictos mundiales.",
                                "Agroindustria: Campos de alta productividad, ganadería regenerativa y viñedos.",
                                "Institucionalidad: Máximos índices de transparencia legal y respeto a la propiedad.",
                                "Ecosistemas: Cordilleras, fiordos y lagos protegidos de belleza sin igual."
                        ),
                        false, false
                ),
                new Territorio(
                        "Republica de Singapur", "734 km²", 734.0, "5.6M hab.", 5600000L,
                        "$32,000,000", 32000000.0, "Hub Financiero", "Estrategico",
                        "/img/territorio_singapur.jpg",
                        "El principal centro financiero y logístico de Asia-Pacífico. Territorio hiperconectado con infraestructuras futuristas y dominio de rutas comerciales de alto tonelaje marítimo y aéreo.",
                        List.of(
                                "Comercio: Uno de los puertos comerciales de mayor volumen del mundo.",
                                "Finanzas: Sede regional de los fondos soberanos e instituciones bancarias más influyentes.",
                                "Smart Territory: Red digital y de telecomunicaciones con tecnología de última generación.",
                                "Seguridad Jurídica: Sistema legal eficiente y favorable para el crecimiento de capital."
                        ),
                        true, false
                ),
                new Territorio(
                        "Fiordos de Noruega", "385,207 km²", 385207.0, "5.4M hab.", 5400000L,
                        "$19,400,000", 19400000.0, "Alta Plusvalia", "Sustentable",
                        "/img/territorio_noruega.jpg",
                        "Nación pionera en bienestar humano, sostenibilidad y solidez fiscal. Sus majestuosos fiordos albergan reservas energéticas limpias, soberanía alimentaria y uno de los mayores fondos soberanos del planeta.",
                        List.of(
                                "Fondo Soberano: Respaldo financiero público extraordinario y estable.",
                                "Energía: Matriz hidroeléctrica limpia y renovable con excedentes exportables.",
                                "Índice de Desarrollo: Reconocida sistemáticamente en la cima del IDH mundial.",
                                "Patrimonio: Territorios costeros y glaciares protegidos de incalculable valor ambiental."
                        ),
                        false, false
                ),
                new Territorio(
                        "Groenlandia Artica", "2,166,086 km²", 2166086.0, "56,500 hab.", 56500L,
                        "$9,750,000", 9750000.0, "Estrategico", "Oferta Especial",
                        "/img/territorio_groenlandia.jpg",
                        "La mayor isla del globo terráqueo y la nueva frontera de inversión geopolítica. Concentra los más ricos yacimientos vírgenes de tierras raras y domina la apertura de las rutas de navegación árticas.",
                        List.of(
                                "Tierras Raras: Depósitos minerales críticos para las industrias del futuro y baterías.",
                                "Paso Marítimo: Dominio geográfico sobre las rutas de navegación árticas en expansión.",
                                "Extensión: Gran reserva territorial con proyección de crecimiento exponencial.",
                                "Exclusividad: Una de las adquisiciones soberanas más ambiciosas de la era moderna."
                        ),
                        false, true
                )
        );

        territorioRepository.saveAll(iniciales);
    }

    /** Siembra los 6 articulos iniciales del blog en la tabla articulos_blog */
    private void inicializarBlog() {
        if (articuloBlogRepository.count() > 0) return;

        List<ArticuloBlog> articulos = List.of(
                new ArticuloBlog(
                        "Islandia: el territorio mas sustentable del planeta",
                        "Analizamos por que Islandia lidera los indices de calidad de vida y como eso impacta su valor territorial a largo plazo.",
                        "nuevo", "Nuevos Territorios", "12 Sep 2026", "/img/territorio_islandia.jpg"
                ),
                new ArticuloBlog(
                        "Suiza: estabilidad financiera como activo territorial",
                        "El sistema bancario y la neutralidad historica hacen de Suiza una inversion de largo plazo inigualable y un refugio seguro.",
                        "mercado", "Mercado", "15 Sep 2026", "/img/territorio_suiza.jpg"
                ),
                new ArticuloBlog(
                        "Monaco: el microestado mas caro del mundo",
                        "Con solo 2 km², Monaco concentra mas riqueza por metro cuadrado que cualquier otro lugar del planeta tierra.",
                        "oferta", "Ofertas", "17 Sep 2026", "/img/territorio_monaco.jpg"
                ),
                new ArticuloBlog(
                        "Seychelles: paraiso tropical de alta demanda estival",
                        "El auge del turismo de lujo en el Indico convierte a Seychelles en un activo con alta rentabilidad estacional y exclusividad.",
                        "temporada", "Temporada", "19 Sep 2026", "/img/territorio_seychelles.jpg"
                ),
                new ArticuloBlog(
                        "Singapur: hub financiero de Asia-Pacifico",
                        "Como la innovacion digital, la seguridad juridica y la conectividad portuaria posicionan a Singapur en la vanguardia geopolitica.",
                        "mercado", "Mercado", "22 Sep 2026", "/img/territorio_singapur.jpg"
                ),
                new ArticuloBlog(
                        "Groenlandia y las nuevas rutas de comercio polar",
                        "Descubre por que las grandes potencias mundiales estan fijando su atencion en los recursos minerales inexplorados de Groenlandia.",
                        "nuevo", "Nuevos Territorios", "25 Sep 2026", "/img/territorio_groenlandia.jpg"
                )
        );

        articuloBlogRepository.saveAll(articulos);
    }

    /** Siembra las 4 transacciones iniciales del panel admin en la tabla transacciones */
    private void inicializarTransacciones() {
        if (transaccionRepository.count() > 0) return;

        List<Transaccion> iniciales = List.of(
                new Transaccion("#TR-1024", 1L, "Suiza Alpina", "john.doe@example.com", "John Doe", "john.doe@example.com", "+56 9 1111 1111", "SWIFT", "18/09/2026", "$18,500,000", 18500000.0, "Completado"),
                new Transaccion("#TR-1025", 2L, "Principado de Monaco", "maria.s@example.com", "Maria S.", "maria.s@example.com", "+56 9 2222 2222", "Escrow", "19/09/2026", "$28,000,000", 28000000.0, "Pendiente"),
                new Transaccion("#TR-1026", 4L, "Atolon de Seychelles", "invest.corp@global.com", "Invest Corp", "invest.corp@global.com", "+56 9 3333 3333", "SWIFT", "20/09/2026", "$11,800,000", 11800000.0, "Completado"),
                new Transaccion("#TR-1027", 3L, "Islandia Boreal", "viking.holdings@nordic.com", "Viking Holdings", "viking.holdings@nordic.com", "+56 9 4444 4444", "Bitcoin (BTC)", "20/09/2026", "$14,200,000", 14200000.0, "Completado")
        );

        transaccionRepository.saveAll(iniciales);
    }
}
