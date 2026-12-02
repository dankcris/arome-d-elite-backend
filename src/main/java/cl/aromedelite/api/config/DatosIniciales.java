package cl.aromedelite.api.config;

import cl.aromedelite.api.model.Producto;
import cl.aromedelite.api.model.Rol;
import cl.aromedelite.api.model.Usuario;
import cl.aromedelite.api.repository.ProductoRepository;
import cl.aromedelite.api.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

// Carga usuarios y productos de ejemplo la primera vez que se levanta la API (solo si las tablas están vacías)
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargar(UsuarioRepository usuarios, ProductoRepository productos, PasswordEncoder encoder) {
        return args -> {
            if (usuarios.count() == 0) {
                usuarios.save(new Usuario("Administrador", "admin@aromedelite.cl", encoder.encode("Admin123!"), Rol.ADMIN));
                usuarios.save(new Usuario("Cliente Demo", "cliente@aromedelite.cl", encoder.encode("Cliente123!"), Rol.CLIENTE));
            }
            if (productos.count() == 0) {
                cargarProductos(productos);
            }
        };
    }

    private void cargarProductos(ProductoRepository repo) {
        repo.save(crear("sauvage-dior", "Sauvage", "Dior", "Masculinos", "Fragancia masculina de Dior.", 89990, 79990, 10,
                "https://imgs.search.brave.com/8dcFHXEQYiEPBbmya4QF7yOIvi3UNOaa3EVQ5AQ_3d8/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pLnBp/bmltZy5jb20vb3Jp/Z2luYWxzL2ZiLzc2/LzNjL2ZiNzYzYzZm/YmVhZWFkMDVhZjZh/ZmZiMzI0MDVlYjQ5/LmpwZw"));
        repo.save(crear("bleu-de-chanel", "Bleu de Chanel", "Chanel", "Masculinos", "Fragancia masculina de Chanel.", 95990, null, 8,
                "https://imgs.search.brave.com/wxnfrsLA4X1MDTOEy5MXbUIcaSIiio5IuBd0FSvUoGg/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9taXIt/czMtY2RuLWNmLmJl/aGFuY2UubmV0L3By/b2plY3RfbW9kdWxl/cy9mcy85YjE4MDcz/NjgxMzQ5My41NzJh/MjQxZDk0MTYyLmpw/Zw"));
        repo.save(crear("chanel-n5", "Chanel N°5", "Chanel", "Femeninos", "Fragancia femenina clásica de Chanel.", 99990, null, 6,
                "https://imgs.search.brave.com/r96K3bD6ZGziEsgPOVGlO2oGm-hzFDIgOGXoOkS15b8/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pbWFn/ZXMudW5zcGxhc2gu/Y29tL3Bob3RvLTE3/Njk2NzEzMjcxNDct/YmI0OWJjNDVlOWY2/P2ZtPWpwZyZxPTYw/Jnc9MzAwMCZhdXRv/PWZvcm1hdCZmaXQ9/Y3JvcCZpeGxpYj1y/Yi00LjEuMCZpeGlk/PU0zd3hNakEzZkRC/OE1IeHpaV0Z5WTJo/OE1UUjhmR05vWVc1/bGJDVXlNRzV2TGpW/OFpXNThNSHg4TUh4/OGZEQT0"));
        repo.save(crear("la-vie-est-belle", "La Vie Est Belle", "Lancôme", "Femeninos", "Fragancia femenina de Lancôme.", 92990, null, 12,
                "https://imgs.search.brave.com/oFo2vldtudnUnwqw5l7DsIAfX7E9JXe8B1eifmqk_es/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly93d3cu/bGFuY29tZS5jby51/ay9vbi9kZW1hbmR3/YXJlLnN0YXRpYy8t/L1NpdGVzLWxhbmNv/bWUtZW1lYS13ZXN0/LW5nLUxpYnJhcnkv/ZGVmYXVsdC9kd2Qz/MTQxYTMxL2ltYWdl/cy9wZHAvMDAwMjct/TEFDL2xhYy1sYS12/aWUtZXN0LWJlbGxl/LWVhdS1kZS1wYXJm/dW0tMTAwbWwtMzYx/NDI3Mzc0OTM4MV9U/T1BfMDIuanBn"));
        repo.save(crear("ck-one", "CK One", "Calvin Klein", "Unisex", "Fragancia unisex de Calvin Klein.", 64990, 54990, 15,
                "/ck_one.webp"));
    }

    private Producto crear(String slug, String nombre, String marca, String categoria, String descripcion,
                           int precio, Integer precioOferta, int stock, String imagen) {
        Producto p = new Producto();
        p.setSlug(slug);
        p.setNombre(nombre);
        p.setMarca(marca);
        p.setCategoria(categoria);
        p.setDescripcion(descripcion);
        p.setPrecio(precio);
        p.setPrecioOferta(precioOferta);
        p.setStock(stock);
        p.setImagen(imagen);
        return p;
    }
}
