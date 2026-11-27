package com.ipn.burritolector.config;
import com.ipn.burritolector.model.Libro;
import com.ipn.burritolector.model.Rol;
import com.ipn.burritolector.model.Usuario;
import com.ipn.burritolector.repository.LibroRepository;
import com.ipn.burritolector.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final LibroRepository libros;
    private final PasswordEncoder encoder;

    @Value("${app.admin.correo:admin@burritolector.com}")
    private String adminCorreo;

    @Value("${app.admin.clave:Admin123!}")
    private String adminClave;

    @Value("${app.admin.nombre:Administrador}")
    private String adminNombre;

    @Override
    public void run(String... args) {
        String correoAdmin = adminCorreo.trim().toLowerCase();

        Usuario admin = usuarios.findByCorreo(correoAdmin).orElseGet(Usuario::new);
        admin.setNombreCompleto(adminNombre.trim());
        admin.setCorreo(correoAdmin);
        admin.setClave(encoder.encode(adminClave));
        admin.setRol(Rol.ADMIN);
        usuarios.save(admin);

        if (libros.count() == 0) {
            libros.save(libro(
                    "Cien años de soledad",
                    "Gabriel García Márquez",
                    "Sudamericana",
                    "Realismo mágico",
                    "Cien años de soledad sigue a siete generaciones de los Buendía, desde que José Arcadio y Úrsula fundan Macondo guiados por un sueño, hasta su destrucción centenaria."
            ));
            libros.save(libro(
                    "Primer Contacto",
                    "Francisco José Segovia Ramos",
                    "Trillas",
                    "Ciencia Ficción",
                    "Antología de ciencia ficción cuyo tema central es el primer encuentro entre la humanidad y una especie extraterrestre."
            ));
            libros.save(libro(
                    "El nadador en el mar secreto",
                    "William Kotzwinkle",
                    "Anagrama",
                    "Drama",
                    "Una breve y conmovedora novela sobre el nacimiento de un hijo y la fragilidad de la vida."
            ));
        }
    }

    private Libro libro(String titulo, String autores, String editorial, String genero, String sinopsis) {
        Libro l = new Libro();
        l.setTitulo(titulo);
        l.setAutores(autores);
        l.setEditorial(editorial);
        l.setGenero(genero);
        l.setSinopsis(sinopsis);
        return l;
    }
}
