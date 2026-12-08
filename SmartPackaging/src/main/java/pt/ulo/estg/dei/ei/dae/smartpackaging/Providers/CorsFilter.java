package pt.ulo.estg.dei.ei.dae.smartpackaging.Providers;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.util.Set;
// Não é necessário tratar OPTIONS manualmente,
// pois o Jakarta REST já responde automaticamente.

// Vary: Origin fica fora do if porque a resposta
// pode variar consoante a origem do pedido.
@Provider
public class CorsFilter implements ContainerResponseFilter {

    private static final Set<String> ALLOWED_ORIGINS = Set.of(
            "http://localhost:3000",
            "http://localhost:5173"
    );

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext)
            throws IOException {

        String origin = requestContext.getHeaderString("Origin");

        responseContext.getHeaders().add("Vary", "Origin");

        if (origin != null && ALLOWED_ORIGINS.contains(origin)) {

            responseContext.getHeaders().putSingle(
                    "Access-Control-Allow-Origin",
                    origin
            );

            responseContext.getHeaders().putSingle(
                    "Access-Control-Allow-Credentials",
                    "true"
            );

            responseContext.getHeaders().putSingle(
                    "Access-Control-Allow-Methods",
                    "GET, POST, PUT, PATCH, DELETE, OPTIONS"
            );

            responseContext.getHeaders().putSingle(
                    "Access-Control-Allow-Headers",
                    "Content-Type, Authorization"
            );

            responseContext.getHeaders().putSingle(
                    "Access-Control-Max-Age",
                    "3600"
            );
        }
    }
}