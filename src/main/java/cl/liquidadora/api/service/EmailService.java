package cl.liquidadora.api.service;

import cl.liquidadora.api.exception.ReglaNegocioException;
import cl.liquidadora.api.model.Orden;
import cl.liquidadora.api.model.OrdenDetalle;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class EmailService {

    // Estados en los que el pago ya fue confirmado por Webpay
    private static final List<String> ESTADOS_PAGADOS = List.of("Pagada", "Enviado", "Entregado");

    private final JavaMailSender mailSender;
    private final OrdenService ordenService;

    @Value("${app.mail.from:}")
    private String remitente;

    public EmailService(JavaMailSender mailSender, OrdenService ordenService) {
        this.mailSender = mailSender;
        this.ordenService = ordenService;
    }

    @Transactional(readOnly = true)
    public void enviarBoleta(Integer idOrden) {
        Orden orden = ordenService.obtenerPorId(idOrden);

        if (!ESTADOS_PAGADOS.contains(orden.getEstado())) {
            throw new ReglaNegocioException("Solo se puede enviar la boleta de una orden con el pago aprobado.");
        }
        if (orden.getCorreoCliente() == null || orden.getCorreoCliente().isBlank()) {
            throw new ReglaNegocioException("La orden no tiene un correo asociado.");
        }
        if (remitente == null || remitente.isBlank()) {
            throw new ReglaNegocioException(
                    "Falta configurar el remitente: app.mail.from está vacío (revisa MAIL_USER o application.properties).");
        }

        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, "UTF-8");
            helper.setFrom(remitente, "Liquidadora Lorben");
            helper.setTo(orden.getCorreoCliente().trim());
            helper.setSubject("Boleta compra #" + orden.getNumeroOrden());
            helper.setText(armarHtml(orden), true);
            mailSender.send(mensaje);
        } catch (Exception e) {
            // DIAGNÓSTICO: muestra la causa real. Cuando funcione, vuelve al mensaje genérico.
            e.printStackTrace();
            Throwable causa = e;
            while (causa.getCause() != null) causa = causa.getCause();
            throw new ReglaNegocioException(
                    "No se pudo enviar el correo: " + causa.getClass().getSimpleName() + " - " + causa.getMessage());
        }
    }

    private String armarHtml(Orden o) {
        NumberFormat precio = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        StringBuilder filas = new StringBuilder();
        for (OrdenDetalle d : o.getDetalles()) {
            filas.append("<tr>")
                .append("<td style='padding:6px;border-bottom:1px solid #eee'>")
                .append(HtmlUtils.htmlEscape(d.getNombreProducto())).append("</td>")
                .append("<td style='padding:6px;border-bottom:1px solid #eee;text-align:center'>")
                .append(d.getCantidad()).append("</td>")
                .append("<td style='padding:6px;border-bottom:1px solid #eee;text-align:right'>$")
                .append(precio.format(d.getPrecioUnitario())).append("</td>")
                .append("<td style='padding:6px;border-bottom:1px solid #eee;text-align:right'>$")
                .append(precio.format(d.getSubtotal())).append("</td>")
                .append("</tr>");
        }

        String direccion = HtmlUtils.htmlEscape(o.getCalle())
                + (o.getDepartamento() != null && !o.getDepartamento().isBlank()
                    ? ", " + HtmlUtils.htmlEscape(o.getDepartamento()) : "")
                + ", " + HtmlUtils.htmlEscape(o.getComuna().getNombreComuna())
                + ", " + HtmlUtils.htmlEscape(o.getRegion().getNombreRegion());

        String fecha = o.getFechaOrden() != null
                ? o.getFechaOrden().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";

        return "<div style='font-family:Arial,sans-serif;max-width:600px;margin:auto'>"
            + "<h2 style='color:#1f5f3a'>¡Gracias por tu compra en Liquidadora Lorben!</h2>"
            + "<p>Hola " + HtmlUtils.htmlEscape(o.getNombreCliente()) + ", este es el resumen de tu compra.</p>"
            + "<p><b>Orden:</b> #" + HtmlUtils.htmlEscape(o.getNumeroOrden()) + "<br>"
            + "<b>Fecha:</b> " + fecha + "<br>"
            + "<b>Entrega:</b> " + HtmlUtils.htmlEscape(o.getOpcionEntrega()) + "<br>"
            + "<b>Dirección:</b> " + direccion + "</p>"
            + "<table style='width:100%;border-collapse:collapse'>"
            + "<thead><tr style='background:#f3f3f3'>"
            + "<th style='padding:6px;text-align:left'>Producto</th>"
            + "<th style='padding:6px'>Cant.</th>"
            + "<th style='padding:6px;text-align:right'>Precio</th>"
            + "<th style='padding:6px;text-align:right'>Subtotal</th>"
            + "</tr></thead><tbody>" + filas + "</tbody></table>"
            + "<h3 style='text-align:right'>Total pagado: $" + precio.format(o.getTotal()) + "</h3>"
            + "<p style='color:#777;font-size:12px'>Liquidadora Abarrotes Lorben · Froilán Lagos Sepúlveda 1384, La Florida</p>"
            + "</div>";
    }
}