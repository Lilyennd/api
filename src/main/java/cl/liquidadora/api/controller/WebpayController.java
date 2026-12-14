package cl.liquidadora.api.controller;

import cl.liquidadora.api.exception.ReglaNegocioException;
import cl.liquidadora.api.model.Orden;
import cl.liquidadora.api.service.EmailService;
import cl.liquidadora.api.service.OrdenService;
import cl.liquidadora.api.service.WebpayService;
import cl.transbank.webpay.webpayplus.responses.WebpayPlusTransactionCommitResponse;
import cl.transbank.webpay.webpayplus.responses.WebpayPlusTransactionCreateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/webpay")
@RequiredArgsConstructor
@Tag(name = "Webpay", description = "Pago con Webpay Plus (Transbank)")
public class WebpayController {

    private final WebpayService webpayService;
    private final OrdenService ordenService;
    private final EmailService emailService;

    @Value("${app.front-url:http://localhost:5173}")
    private String frontUrl;

    // RUTA 1: el front la llama al presionar "Pagar", con la orden ya creada (Pendiente)
    @PostMapping("/crear")
    @Operation(summary = "Inicia el pago Webpay de una orden propia (el monto sale de la base de datos)")
    public ResponseEntity<?> crear(@RequestParam("id_orden") Integer idOrden, Authentication auth) {
        Orden orden = ordenService.obtenerPorId(idOrden);

        Integer idActual = (Integer) auth.getPrincipal();
        boolean duenio = orden.getUsuario() != null && orden.getUsuario().getIdUsuario().equals(idActual);
        if (!duenio) throw new AccessDeniedException("No tienes acceso a esta orden.");
        if (!"Pendiente".equals(orden.getEstado())) {
            throw new ReglaNegocioException("La orden ya fue procesada.");
        }

        // Webpay en CLP exige un monto entero
        double monto = orden.getTotal().setScale(0, RoundingMode.HALF_UP).doubleValue();

        try {
            WebpayPlusTransactionCreateResponse resp =
                    webpayService.iniciarPago(orden.getNumeroOrden(), String.valueOf(orden.getIdOrden()), monto);
            return ResponseEntity.ok(Map.of("token", resp.getToken(), "url", resp.getUrl()));
        } catch (Exception e) {
            throw new ReglaNegocioException("No se pudo iniciar el pago con Webpay.");
        }
    }

    // RUTA 2: Transbank manda aquí al navegador del cliente (token_ws por POST, o TBK_* si anuló o expiró)
    @RequestMapping(value = "/retorno", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Void> retorno(
            @RequestParam(name = "token_ws", required = false) String tokenWs,
            @RequestParam(name = "TBK_TOKEN", required = false) String tbkToken,
            @RequestParam(name = "TBK_ORDEN_COMPRA", required = false) String tbkOrden) {
        try {
            // Pago completado: se confirma con Transbank
            if (tokenWs != null && tbkToken == null) {
                WebpayPlusTransactionCommitResponse resp = webpayService.confirmarPago(tokenWs);
                Orden orden = ordenService.obtenerPorNumero(resp.getBuyOrder());

                boolean aprobado = resp.getResponseCode() == 0
                        && "AUTHORIZED".equals(resp.getStatus())
                        && orden.getTotal().compareTo(BigDecimal.valueOf(resp.getAmount())) == 0;

                if ("Pendiente".equals(orden.getEstado())) {
                    ordenService.cambiarEstado(orden.getIdOrden(), aprobado ? "Pagada" : "Pago fallido", null, true);

                    // La boleta llega sola al correo del cliente
                    if (aprobado) {
                        try {
                            emailService.enviarBoleta(orden.getIdOrden());
                        } catch (Exception e) {
                            // si falla el correo, el pago igual queda registrado
                        }
                    }
                }
                return irAlFront(aprobado ? "/pagoCorrecto/" : "/pagoError/", orden.getIdOrden());
            }

            // El cliente anuló en Webpay, o se acabó el tiempo del formulario
            if (tbkOrden != null) {
                Orden orden = ordenService.obtenerPorNumero(tbkOrden);
                if ("Pendiente".equals(orden.getEstado())) {
                    ordenService.cambiarEstado(orden.getIdOrden(), "Pago fallido", null, true);
                }
                return irAlFront("/pagoError/", orden.getIdOrden());
            }
        } catch (Exception e) {
            // cae al error genérico de abajo
        }
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .location(URI.create(frontUrl + "/pagoError")).build();
    }

    private ResponseEntity<Void> irAlFront(String ruta, Integer idOrden) {
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .location(URI.create(frontUrl + ruta + idOrden)).build();
    }
}