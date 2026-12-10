package com.duoc.mscompras.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.duoc.mscompras.dto.CompraRequest;
import com.duoc.mscompras.dto.CompraResponse;
import com.duoc.mscompras.exception.ApiException;
import com.duoc.mscompras.model.Compra;
import com.duoc.mscompras.model.Evento;
import com.duoc.mscompras.repository.CompraRepository;
import com.duoc.mscompras.repository.EventoRepository;
import com.duoc.mscompras.security.UsuarioActual;

import lombok.RequiredArgsConstructor;

/**
 * CAPA 4 de seguridad: acceso al recurso.
 * @PreAuthorize ya revisó el ROL; aquí se revisa que la compra sea DE ESA PERSONA.
 *  - CLIENTE: solo sus compras activas.
 *  - ADMIN:   todas, incluso las desactivadas.
 */
@Service
@RequiredArgsConstructor
public class CompraService {

    private final CompraRepository compraRepository;
    private final EventoRepository eventoRepository;

    // Reservar entradas: genera el RESUMEN DE COMPRA (la boleta)
    @Transactional
    public CompraResponse comprar(CompraRequest request, UsuarioActual usuario) {
        String nombreEvento = request.nombreEvento().trim();
        Evento evento = eventoRepository.findByNombreIgnoreCase(nombreEvento)
                .orElseThrow(() -> ApiException.noEncontrado("No existe un evento con el nombre '" + nombreEvento + "'"));

        if (!evento.isDisponible() || evento.getFecha().isBefore(LocalDate.now())) {
            throw ApiException.conflicto("El evento '" + evento.getNombre() + "' no está disponible para la venta");
        }

        // El total se calcula con el precio de la BD, nunca con uno que mande el cliente
        BigDecimal precioUnitario = evento.getPrecio();
        BigDecimal precioTotal = precioUnitario.multiply(BigDecimal.valueOf(request.cantidad()));

        Compra compra = new Compra();
        compra.setNombreCliente(request.nombreCliente().trim());
        compra.setEmailCliente(request.emailCliente().trim().toLowerCase(Locale.ROOT));
        compra.setEvento(evento);
        compra.setCantidad(request.cantidad());
        compra.setPrecioUnitario(precioUnitario);
        compra.setPrecioTotal(precioTotal);
        compra.setFechaCompra(LocalDateTime.now());
        compra.setUsuarioId(usuario.id());   // dueño = quien viene en el token
        compra.setActiva(true);

        Compra guardada = compraRepository.save(compra);

        // SPRINT SEMANA 7 (RabbitMQ): aquí el productor enviará la boleta a la cola,
        // justo después de guardar la compra. Ver el plan de trabajo.

        return CompraResponse.desde(guardada);
    }

    // Listar compras, con filtro opcional por nombre de evento
    @Transactional(readOnly = true)
    public List<CompraResponse> listar(String nombreEvento, UsuarioActual usuario) {
        List<Compra> compras = usuario.esAdmin()
                ? compraRepository.findAll()                                   // admin: todas
                : compraRepository.findByUsuarioIdAndActivaTrue(usuario.id()); // cliente: solo las suyas

        return compras.stream()
                .filter(compra -> esDelEvento(compra, nombreEvento))
                .map(CompraResponse::desde)
                .toList();
    }

    // Ver una compra por su número de resumen
    @Transactional(readOnly = true)
    public CompraResponse obtener(Long numero, UsuarioActual usuario) {
        Compra compra = compraRepository.findById(numero)
                .orElseThrow(() -> noExiste(numero));

        if (usuario.esAdmin()) {
            return CompraResponse.desde(compra);
        }
        if (!compra.isActiva()) {
            throw noExiste(numero);   // desactivada: para el cliente "ya no existe" (404)
        }
        if (!usuario.id().equals(compra.getUsuarioId())) {
            throw ApiException.prohibido("La compra N° " + numero + " no te pertenece");   // 403
        }
        return CompraResponse.desde(compra);
    }

    // Desactivado lógico: no se borra de la BD, solo queda activa = false (solo ADMIN)
    @Transactional
    public void desactivar(Long numero) {
        Compra compra = compraRepository.findById(numero)
                .orElseThrow(() -> noExiste(numero));
        compra.setActiva(false);
        compraRepository.save(compra);
    }

    // Sin filtro (null o vacío) pasan todas; con filtro, solo las de ese evento
    private boolean esDelEvento(Compra compra, String nombreEvento) {
        if (nombreEvento == null || nombreEvento.isBlank()) {
            return true;
        }
        return compra.getEvento().getNombre().equalsIgnoreCase(nombreEvento.trim());
    }

    private ApiException noExiste(Long numero) {
        return ApiException.noEncontrado("No existe la compra N° " + numero);
    }
}
