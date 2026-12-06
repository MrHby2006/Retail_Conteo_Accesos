package cl.rinconsur.gateway.seguridad;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ServerWebExchange;

import cl.rinconsur.gateway.dto.SesionDTO;
import reactor.core.publisher.Mono;

@Component
public class FiltroSesion implements GlobalFilter, Ordered {

    public static final String USUARIO_ID = "X-Usuario-Id";
    public static final String USUARIO_ROL = "X-Usuario-Rol";

    @Autowired
    private WebClient.Builder webClientBuilder;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest peticion = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove(USUARIO_ID);
                    h.remove(USUARIO_ROL);
                })
                .build();
        String metodo = peticion.getMethod().name();
        String ruta = peticion.getURI().getPath();

        if (Privilegios.esPublica(metodo, ruta)) {
            return chain.filter(exchange.mutate().request(peticion).build());
        }

        String autorizacion = peticion.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (autorizacion == null || !autorizacion.startsWith("Bearer ")) {
            return responder(exchange, HttpStatus.UNAUTHORIZED, "Debes iniciar sesión");
        }

        return buscarSesion(autorizacion)
                .flatMap(sesion -> {
                    String error = Privilegios.revisar(metodo, ruta, sesion);
                    if (error != null) {
                        return responder(exchange, HttpStatus.FORBIDDEN, error);
                    }
                    ServerHttpRequest conUsuario = peticion.mutate()
                            .header(USUARIO_ID, String.valueOf(sesion.getIdUsuario()))
                            .header(USUARIO_ROL, sesion.getCodigoRol())
                            .build();
                    return chain.filter(exchange.mutate().request(conUsuario).build());
                })
                .onErrorResume(ErrorSesion.class, e -> responder(exchange, e.estado, e.getMessage()));
    }

    private Mono<SesionDTO> buscarSesion(String autorizacion) {
        return webClientBuilder.build()
                .get()
                .uri("http://ms-usuarios/api/v1/auth/sesion")
                .header(HttpHeaders.AUTHORIZATION, autorizacion)
                .retrieve()
                .bodyToMono(SesionDTO.class)
                .onErrorMap(WebClientResponseException.Unauthorized.class,
                        e -> new ErrorSesion(HttpStatus.UNAUTHORIZED, e.getResponseBodyAsString(StandardCharsets.UTF_8)))
                .onErrorMap(e -> !(e instanceof ErrorSesion),
                        e -> new ErrorSesion(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo revisar tu sesión. Intenta de nuevo"));
    }

    private Mono<Void> responder(ServerWebExchange exchange, HttpStatus estado, String mensaje) {
        ServerHttpResponse respuesta = exchange.getResponse();
        respuesta.setStatusCode(estado);
        respuesta.getHeaders().setContentType(new MediaType("text", "plain", StandardCharsets.UTF_8));
        DataBuffer cuerpo = respuesta.bufferFactory().wrap(mensaje.getBytes(StandardCharsets.UTF_8));
        return respuesta.writeWith(Mono.just(cuerpo));
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private static class ErrorSesion extends RuntimeException {
        private final HttpStatus estado;

        ErrorSesion(HttpStatus estado, String mensaje) {
            super(mensaje);
            this.estado = estado;
        }
    }
}
