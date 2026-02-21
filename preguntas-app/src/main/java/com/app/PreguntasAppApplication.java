package com.app;

import com.app.entity.Opcion;
import com.app.entity.PreguntaSeleccionMultiple;
import com.app.entity.PreguntaSeleccionUnica;
import com.app.entity.PreguntaVerdaderoFalso;
import com.app.repository.PreguntaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PreguntasAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(PreguntasAppApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(PreguntaRepository preguntaRepo,
            com.app.repository.TemaRepository temaRepo,
            com.app.repository.UserRepository userRepo,
            org.springframework.security.crypto.password.PasswordEncoder encoder) {
        return args -> {

            // ALWAYS ensure users exist
            if (userRepo.findByUsername("admin").isEmpty()) {
                com.app.entity.User admin = new com.app.entity.User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setEmail("admin@preguntasapp.com");
                admin.setRole("ADMIN");
                admin.setEnabled(true);
                userRepo.save(admin);
                System.out.println("✅ Admin user created");
            }

            if (userRepo.findByUsername("usuario").isEmpty()) {
                com.app.entity.User user = new com.app.entity.User();
                user.setUsername("usuario");
                user.setPassword(encoder.encode("usuario123"));
                user.setEmail("usuario@preguntasapp.com");
                user.setRole("USER");
                user.setEnabled(true);
                userRepo.save(user);
                System.out.println("✅ Regular user created");
            }

            // Skip questions and temas if already seeded
            if (preguntaRepo.count() > 0) {
                System.out.println("⚠️ Questions already seeded. Skipping questions/temas...");
                return;
            }

            // Create temas
            com.app.entity.Tema temaJava = temaRepo.save(new com.app.entity.Tema("Java"));
            com.app.entity.Tema temaSpring = temaRepo.save(new com.app.entity.Tema("Spring Boot"));
            com.app.entity.Tema temaBD = temaRepo.save(new com.app.entity.Tema("Bases de Datos"));

            // ============================
            // TEMA: Java (10 preguntas)
            // ============================

            // VF 1
            PreguntaVerdaderoFalso jvf1 = new PreguntaVerdaderoFalso();
            jvf1.setEnunciado("Java es un lenguaje de programación orientado a objetos.");
            jvf1.setRespuestaCorrecta(true);
            jvf1.setTema(temaJava);
            preguntaRepo.save(jvf1);

            // VF 2
            PreguntaVerdaderoFalso jvf2 = new PreguntaVerdaderoFalso();
            jvf2.setEnunciado("En Java, las variables primitivas se almacenan en el heap.");
            jvf2.setRespuestaCorrecta(false);
            jvf2.setTema(temaJava);
            preguntaRepo.save(jvf2);

            // VF 3
            PreguntaVerdaderoFalso jvf3 = new PreguntaVerdaderoFalso();
            jvf3.setEnunciado("Java soporta herencia múltiple de clases.");
            jvf3.setRespuestaCorrecta(false);
            jvf3.setTema(temaJava);
            preguntaRepo.save(jvf3);

            // SU 1
            PreguntaSeleccionUnica jsu1 = new PreguntaSeleccionUnica();
            jsu1.setEnunciado("¿Qué palabra clave se usa para heredar de una clase en Java?");
            jsu1.setTema(temaJava);
            addOpcion(jsu1, "implements", false);
            addOpcion(jsu1, "extends", true);
            addOpcion(jsu1, "inherits", false);
            preguntaRepo.save(jsu1);

            // SU 2
            PreguntaSeleccionUnica jsu2 = new PreguntaSeleccionUnica();
            jsu2.setEnunciado("¿Cuál es el tipo de dato por defecto para números enteros en Java?");
            jsu2.setTema(temaJava);
            addOpcion(jsu2, "short", false);
            addOpcion(jsu2, "long", false);
            addOpcion(jsu2, "int", true);
            addOpcion(jsu2, "byte", false);
            preguntaRepo.save(jsu2);

            // SU 3
            PreguntaSeleccionUnica jsu3 = new PreguntaSeleccionUnica();
            jsu3.setEnunciado("¿Qué método se ejecuta primero al iniciar un programa Java?");
            jsu3.setTema(temaJava);
            addOpcion(jsu3, "start()", false);
            addOpcion(jsu3, "init()", false);
            addOpcion(jsu3, "main()", true);
            preguntaRepo.save(jsu3);

            // SM 1
            PreguntaSeleccionMultiple jsm1 = new PreguntaSeleccionMultiple();
            jsm1.setEnunciado("¿Cuáles son modificadores de acceso en Java?");
            jsm1.setTema(temaJava);
            addOpcionM(jsm1, "public", true);
            addOpcionM(jsm1, "private", true);
            addOpcionM(jsm1, "static", false);
            addOpcionM(jsm1, "protected", true);
            preguntaRepo.save(jsm1);

            // SM 2
            PreguntaSeleccionMultiple jsm2 = new PreguntaSeleccionMultiple();
            jsm2.setEnunciado("¿Cuáles son tipos primitivos en Java?");
            jsm2.setTema(temaJava);
            addOpcionM(jsm2, "int", true);
            addOpcionM(jsm2, "String", false);
            addOpcionM(jsm2, "boolean", true);
            addOpcionM(jsm2, "double", true);
            preguntaRepo.save(jsm2);

            // VF 4
            PreguntaVerdaderoFalso jvf4 = new PreguntaVerdaderoFalso();
            jvf4.setEnunciado("En Java, un array puede cambiar de tamaño después de ser creado.");
            jvf4.setRespuestaCorrecta(false);
            jvf4.setTema(temaJava);
            preguntaRepo.save(jvf4);

            // SU 4
            PreguntaSeleccionUnica jsu4 = new PreguntaSeleccionUnica();
            jsu4.setEnunciado("¿Qué colección de Java no permite elementos duplicados?");
            jsu4.setTema(temaJava);
            addOpcion(jsu4, "ArrayList", false);
            addOpcion(jsu4, "LinkedList", false);
            addOpcion(jsu4, "HashSet", true);
            addOpcion(jsu4, "Vector", false);
            preguntaRepo.save(jsu4);

            // ============================
            // TEMA: Spring Boot (10 preguntas)
            // ============================

            // VF 1
            PreguntaVerdaderoFalso svf1 = new PreguntaVerdaderoFalso();
            svf1.setEnunciado("Spring Boot incluye un servidor embebido por defecto.");
            svf1.setRespuestaCorrecta(true);
            svf1.setTema(temaSpring);
            preguntaRepo.save(svf1);

            // VF 2
            PreguntaVerdaderoFalso svf2 = new PreguntaVerdaderoFalso();
            svf2.setEnunciado("La anotación @Autowired es obligatoria en constructores con un solo parámetro.");
            svf2.setRespuestaCorrecta(false);
            svf2.setTema(temaSpring);
            preguntaRepo.save(svf2);

            // VF 3
            PreguntaVerdaderoFalso svf3 = new PreguntaVerdaderoFalso();
            svf3.setEnunciado("Spring Boot usa application.properties o application.yml para configuración.");
            svf3.setRespuestaCorrecta(true);
            svf3.setTema(temaSpring);
            preguntaRepo.save(svf3);

            // SU 1
            PreguntaSeleccionUnica ssu1 = new PreguntaSeleccionUnica();
            ssu1.setEnunciado("¿Qué anotación marca un controlador REST en Spring?");
            ssu1.setTema(temaSpring);
            addOpcion(ssu1, "@Controller", false);
            addOpcion(ssu1, "@RestController", true);
            addOpcion(ssu1, "@Service", false);
            addOpcion(ssu1, "@Component", false);
            preguntaRepo.save(ssu1);

            // SU 2
            PreguntaSeleccionUnica ssu2 = new PreguntaSeleccionUnica();
            ssu2.setEnunciado("¿Qué anotación se usa para inyectar dependencias en Spring?");
            ssu2.setTema(temaSpring);
            addOpcion(ssu2, "@Inject", false);
            addOpcion(ssu2, "@Resource", false);
            addOpcion(ssu2, "@Autowired", true);
            preguntaRepo.save(ssu2);

            // SU 3
            PreguntaSeleccionUnica ssu3 = new PreguntaSeleccionUnica();
            ssu3.setEnunciado("¿Qué archivo genera Spring Initializr para la gestión de dependencias con Maven?");
            ssu3.setTema(temaSpring);
            addOpcion(ssu3, "build.gradle", false);
            addOpcion(ssu3, "pom.xml", true);
            addOpcion(ssu3, "settings.xml", false);
            preguntaRepo.save(ssu3);

            // SM 1
            PreguntaSeleccionMultiple ssm1 = new PreguntaSeleccionMultiple();
            ssm1.setEnunciado("¿Cuáles son anotaciones de estereotipo de Spring?");
            ssm1.setTema(temaSpring);
            addOpcionM(ssm1, "@Component", true);
            addOpcionM(ssm1, "@Service", true);
            addOpcionM(ssm1, "@Entity", false);
            addOpcionM(ssm1, "@Repository", true);
            preguntaRepo.save(ssm1);

            // SM 2
            PreguntaSeleccionMultiple ssm2 = new PreguntaSeleccionMultiple();
            ssm2.setEnunciado("¿Qué métodos HTTP se usan habitualmente en una API REST?");
            ssm2.setTema(temaSpring);
            addOpcionM(ssm2, "GET", true);
            addOpcionM(ssm2, "POST", true);
            addOpcionM(ssm2, "SEND", false);
            addOpcionM(ssm2, "DELETE", true);
            preguntaRepo.save(ssm2);

            // VF 4
            PreguntaVerdaderoFalso svf4 = new PreguntaVerdaderoFalso();
            svf4.setEnunciado("@RequestMapping solo se puede usar a nivel de método.");
            svf4.setRespuestaCorrecta(false);
            svf4.setTema(temaSpring);
            preguntaRepo.save(svf4);

            // SU 4
            PreguntaSeleccionUnica ssu4 = new PreguntaSeleccionUnica();
            ssu4.setEnunciado("¿Qué anotación marca la clase principal de una aplicación Spring Boot?");
            ssu4.setTema(temaSpring);
            addOpcion(ssu4, "@SpringBootConfiguration", false);
            addOpcion(ssu4, "@SpringBootApplication", true);
            addOpcion(ssu4, "@EnableAutoConfiguration", false);
            preguntaRepo.save(ssu4);

            // ============================
            // TEMA: Bases de Datos (10 preguntas)
            // ============================

            // VF 1
            PreguntaVerdaderoFalso bvf1 = new PreguntaVerdaderoFalso();
            bvf1.setEnunciado("SQL es un lenguaje de programación orientado a objetos.");
            bvf1.setRespuestaCorrecta(false);
            bvf1.setTema(temaBD);
            preguntaRepo.save(bvf1);

            // VF 2
            PreguntaVerdaderoFalso bvf2 = new PreguntaVerdaderoFalso();
            bvf2.setEnunciado("Una clave primaria puede contener valores NULL.");
            bvf2.setRespuestaCorrecta(false);
            bvf2.setTema(temaBD);
            preguntaRepo.save(bvf2);

            // VF 3
            PreguntaVerdaderoFalso bvf3 = new PreguntaVerdaderoFalso();
            bvf3.setEnunciado("MongoDB es una base de datos NoSQL orientada a documentos.");
            bvf3.setRespuestaCorrecta(true);
            bvf3.setTema(temaBD);
            preguntaRepo.save(bvf3);

            // SU 1
            PreguntaSeleccionUnica bsu1 = new PreguntaSeleccionUnica();
            bsu1.setEnunciado("¿Qué comando SQL se usa para obtener datos de una tabla?");
            bsu1.setTema(temaBD);
            addOpcion(bsu1, "GET", false);
            addOpcion(bsu1, "SELECT", true);
            addOpcion(bsu1, "FETCH", false);
            addOpcion(bsu1, "RETRIEVE", false);
            preguntaRepo.save(bsu1);

            // SU 2
            PreguntaSeleccionUnica bsu2 = new PreguntaSeleccionUnica();
            bsu2.setEnunciado("¿Qué tipo de JOIN devuelve solo las filas coincidentes en ambas tablas?");
            bsu2.setTema(temaBD);
            addOpcion(bsu2, "LEFT JOIN", false);
            addOpcion(bsu2, "INNER JOIN", true);
            addOpcion(bsu2, "FULL JOIN", false);
            addOpcion(bsu2, "CROSS JOIN", false);
            preguntaRepo.save(bsu2);

            // SU 3
            PreguntaSeleccionUnica bsu3 = new PreguntaSeleccionUnica();
            bsu3.setEnunciado("¿Qué cláusula SQL se usa para filtrar resultados?");
            bsu3.setTema(temaBD);
            addOpcion(bsu3, "ORDER BY", false);
            addOpcion(bsu3, "GROUP BY", false);
            addOpcion(bsu3, "WHERE", true);
            preguntaRepo.save(bsu3);

            // SM 1
            PreguntaSeleccionMultiple bsm1 = new PreguntaSeleccionMultiple();
            bsm1.setEnunciado("¿Cuáles son bases de datos relacionales?");
            bsm1.setTema(temaBD);
            addOpcionM(bsm1, "MySQL", true);
            addOpcionM(bsm1, "MongoDB", false);
            addOpcionM(bsm1, "PostgreSQL", true);
            addOpcionM(bsm1, "Redis", false);
            preguntaRepo.save(bsm1);

            // SM 2
            PreguntaSeleccionMultiple bsm2 = new PreguntaSeleccionMultiple();
            bsm2.setEnunciado("¿Cuáles son operaciones del CRUD?");
            bsm2.setTema(temaBD);
            addOpcionM(bsm2, "Create", true);
            addOpcionM(bsm2, "Read", true);
            addOpcionM(bsm2, "Compile", false);
            addOpcionM(bsm2, "Delete", true);
            preguntaRepo.save(bsm2);

            // VF 4
            PreguntaVerdaderoFalso bvf4 = new PreguntaVerdaderoFalso();
            bvf4.setEnunciado("Una foreign key establece una relación entre dos tablas.");
            bvf4.setRespuestaCorrecta(true);
            bvf4.setTema(temaBD);
            preguntaRepo.save(bvf4);

            // SU 4
            PreguntaSeleccionUnica bsu4 = new PreguntaSeleccionUnica();
            bsu4.setEnunciado("¿Qué comando SQL elimina todos los registros de una tabla sin eliminar la estructura?");
            bsu4.setTema(temaBD);
            addOpcion(bsu4, "DROP TABLE", false);
            addOpcion(bsu4, "DELETE ALL", false);
            addOpcion(bsu4, "TRUNCATE TABLE", true);
            preguntaRepo.save(bsu4);

            System.out.println("✅ Seed insertado:");
            System.out.println("   - Usuarios: " + userRepo.count());
            System.out.println("   - Temas: " + temaRepo.count());
            System.out.println("   - Preguntas: " + preguntaRepo.count());
        };
    }

    private void addOpcion(PreguntaSeleccionUnica psu, String texto, boolean correcta) {
        Opcion o = new Opcion();
        o.setTexto(texto);
        o.setCorrecta(correcta);
        o.setPregunta(psu);
        psu.getOpciones().add(o);
    }

    private void addOpcionM(PreguntaSeleccionMultiple psm, String texto, boolean correcta) {
        Opcion o = new Opcion();
        o.setTexto(texto);
        o.setCorrecta(correcta);
        o.setPregunta(psm);
        psm.getOpciones().add(o);
    }

}
