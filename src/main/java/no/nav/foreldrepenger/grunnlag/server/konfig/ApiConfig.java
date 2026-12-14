package no.nav.foreldrepenger.grunnlag.server.konfig;

import java.util.HashSet;
import java.util.Set;

import io.swagger.v3.rest.integration.resources.OpenApiResource;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import no.nav.foreldrepenger.grunnlag.server.CorsResponseFilter;
import no.nav.foreldrepenger.grunnlag.uttak.UttakRest;
import no.nav.foreldrepenger.konfig.Environment;
import no.nav.vedtak.openapi.OpenApiUtils;
import no.nav.vedtak.openapi.TypegenereringOpenApiReader;
import no.nav.vedtak.server.rest.FpRestJacksonFeature;

@ApplicationPath(ApiConfig.API_URI)
public class ApiConfig extends Application {
    private static final Environment ENV = Environment.current();
    public static final String API_URI = "/api";

    public ApiConfig() {
        if (!ENV.isProd()) {
            var contextPath = ENV.getProperty("context.path", "/fpgrunndata");
            OpenApiUtils.openApiConfigFor("Fp-grunndata - specifikasjon for typegenerering frontend", contextPath, this)
                .readerClass(TypegenereringOpenApiReader.class)
                .registerClasses(getApplicationClasses())
                .buildOpenApiContext();
        }
    }

    @Override
    public Set<Class<?>> getClasses() {
        var classes = new HashSet<>(getApplicationClasses());
        classes.add(FpRestJacksonFeature.class);
        if (!ENV.isProd()) {
            classes.add(CorsResponseFilter.class); // CORS - allow all origins
            classes.add(OpenApiResource.class);
        }
        return Set.copyOf(classes);
    }

    private static Set<Class<?>> getApplicationClasses() {
        return Set.of(UttakRest.class);
    }

}
