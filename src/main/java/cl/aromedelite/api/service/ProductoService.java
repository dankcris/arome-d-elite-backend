package cl.aromedelite.api.service;

import cl.aromedelite.api.dto.ProductoDto;
import cl.aromedelite.api.exception.ApiException;
import cl.aromedelite.api.model.Producto;
import cl.aromedelite.api.repository.ProductoRepository;
import java.text.Normalizer;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productos;

    public ProductoService(ProductoRepository productos) {
        this.productos = productos;
    }

    public static ProductoDto aDto(Producto p) {
        return new ProductoDto(p.getId(), p.getSlug(), p.getNombre(), p.getMarca(), p.getCategoria(),
                p.getDescripcion(), p.getPrecio(), p.getPrecioOferta(), p.getStock(), p.getImagen());
    }

    // "Bleu de Chanel" + "Chanel" -> "bleu-de-chanel-chanel"
    public static String crearSlug(String nombre, String marca) {
        String texto = Normalizer.normalize(nombre + " " + marca, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return texto;
    }

    public List<ProductoDto> listar() {
        return productos.findAll().stream().map(ProductoService::aDto).toList();
    }

    public ProductoDto buscar(Long id) {
        return aDto(obtener(id));
    }

    public ProductoDto buscarPorSlug(String slug) {
        return productos.findBySlug(slug)
                .map(ProductoService::aDto)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Producto obtener(Long id) {
        return productos.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    // Regla de negocio: el precio de oferta debe ser menor al precio normal
    private void validarOferta(ProductoDto d) {
        if (d.precio_oferta() != null && d.precio_oferta() >= d.precio()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El precio de oferta debe ser menor al precio normal");
        }
    }

    private void copiar(ProductoDto d, Producto p) {
        p.setNombre(d.nombre().trim());
        p.setMarca(d.marca().trim());
        p.setCategoria(d.categoria());
        p.setDescripcion(d.descripcion());
        p.setPrecio(d.precio());
        p.setPrecioOferta(d.precio_oferta());
        p.setStock(d.stock());
        p.setImagen(d.imagen());
    }

    @Transactional
    public ProductoDto crear(ProductoDto d) {
        validarOferta(d);
        String slug = (d.slug() == null || d.slug().isBlank()) ? crearSlug(d.nombre(), d.marca()) : d.slug().trim();
        if (productos.existsBySlug(slug)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con ese nombre");
        }
        Producto p = new Producto();
        p.setSlug(slug);
        copiar(d, p);
        return aDto(productos.save(p));
    }

    @Transactional
    public ProductoDto actualizar(Long id, ProductoDto d) {
        validarOferta(d);
        Producto p = obtener(id);
        copiar(d, p);
        return aDto(productos.save(p));
    }

    @Transactional
    public void eliminar(Long id) {
        productos.delete(obtener(id));
    }
}
